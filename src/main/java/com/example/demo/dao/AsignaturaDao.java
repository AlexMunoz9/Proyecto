package com.example.demo.dao;

import com.example.demo.model.Asignatura;
import com.example.demo.model.Corte;
import com.example.demo.model.Usuario;
import com.example.demo.util.JpaUtil;
import com.example.demo.util.PlanEstudios;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Objects;

public class AsignaturaDao {

    // Listar asignaturas de la carrera actual

    public List<Asignatura> listar(Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            Usuario usuario = obtenerUsuario(em, usuarioId);

            String carrera = PlanEstudios.normalizarCarrera(
                    usuario.getCarrera()
            );

            if (carrera == null ||
                    !PlanEstudios.tienePensum(carrera)) {

                return List.of();
            }

            return em.createQuery(
                            "SELECT a FROM Asignatura a " +
                                    "WHERE a.usuario.id = :usuarioId " +
                                    "AND a.carrera = :carrera " +
                                    "AND a.activa = true " +
                                    "ORDER BY a.semestre, a.nombre",
                            Asignatura.class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("carrera", carrera)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Registrar asignatura sin semestre

    public Asignatura registrar(
            Long usuarioId,
            String nombre,
            String docente,
            String periodo) {

        return registrar(
                usuarioId, nombre, docente, periodo, null
        );
    }

    // Registrar asignatura en la carrera actual

    public Asignatura registrar(
            Long usuarioId,
            String nombre,
            String docente,
            String periodo,
            Integer semestre) {

        validarNombre(nombre);

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Usuario usuario = obtenerUsuarioBloqueado(
                    em, usuarioId
            );

            String carrera = obtenerCarreraActual(usuario);

            validarDuplicado(
                    em,
                    usuarioId,
                    carrera,
                    nombre,
                    periodo,
                    null
            );

            Asignatura asignatura = new Asignatura(
                    nombre.trim(),
                    docente,
                    periodo,
                    semestre,
                    usuario
            );

            asignatura.setCarrera(carrera);

            em.persist(asignatura);

            // Crear los tres cortes

            for (int i = 1; i <= 3; i++) {

                Corte corte = new Corte(i, asignatura);

                em.persist(corte);
            }

            em.getTransaction().commit();

            return asignatura;

        } catch (RuntimeException e) {

            if (em.getTransaction().isActive()) {

                em.getTransaction().rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Actualizar asignatura sin modificar semestre

    public void actualizar(
            Long id,
            Long usuarioId,
            String nombre,
            String docente,
            String periodo) {

        actualizarInterno(
                id,
                usuarioId,
                nombre,
                docente,
                periodo,
                null,
                false
        );
    }

    // Actualizar asignatura incluyendo semestre

    public void actualizar(
            Long id,
            Long usuarioId,
            String nombre,
            String docente,
            String periodo,
            Integer semestre) {

        actualizarInterno(
                id,
                usuarioId,
                nombre,
                docente,
                periodo,
                semestre,
                true
        );
    }

    // Actualizar datos de una asignatura

    private void actualizarInterno(
            Long id,
            Long usuarioId,
            String nombre,
            String docente,
            String periodo,
            Integer semestre,
            boolean cambiarSemestre) {

        validarNombre(nombre);

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Usuario usuario = obtenerUsuarioBloqueado(
                    em, usuarioId
            );

            String carrera = obtenerCarreraActual(usuario);

            Asignatura asignatura = obtenerAsignatura(
                    em,
                    id,
                    usuarioId,
                    carrera
            );

            validarDuplicado(
                    em,
                    usuarioId,
                    carrera,
                    nombre,
                    periodo,
                    id
            );

            asignatura.setNombre(nombre.trim());
            asignatura.setDocente(docente);
            asignatura.setPeriodo(periodo);

            if (cambiarSemestre) {

                asignatura.setSemestre(semestre);
            }

            em.getTransaction().commit();

        } catch (RuntimeException e) {

            if (em.getTransaction().isActive()) {

                em.getTransaction().rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Desactivar asignatura sin eliminar su historial

    public void eliminar(Long id, Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Usuario usuario = obtenerUsuarioBloqueado(
                    em, usuarioId
            );

            String carrera = obtenerCarreraActual(usuario);

            Asignatura asignatura = obtenerAsignatura(
                    em,
                    id,
                    usuarioId,
                    carrera
            );

            asignatura.setActiva(false);

            em.getTransaction().commit();

        } catch (RuntimeException e) {

            if (em.getTransaction().isActive()) {

                em.getTransaction().rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Obtener usuario

    private Usuario obtenerUsuario(
            EntityManager em,
            Long usuarioId) {

        Usuario usuario = em.find(
                Usuario.class, usuarioId
        );

        if (usuario == null) {

            throw new IllegalArgumentException(
                    "Usuario no encontrado."
            );
        }

        return usuario;
    }

    // Bloquear usuario durante modificaciones académicas

    private Usuario obtenerUsuarioBloqueado(
            EntityManager em,
            Long usuarioId) {

        Usuario usuario = em.find(
                Usuario.class,
                usuarioId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (usuario == null) {

            throw new IllegalArgumentException(
                    "Usuario no encontrado."
            );
        }

        return usuario;
    }

    // Obtener carrera actual del usuario

    private String obtenerCarreraActual(Usuario usuario) {

        String carrera = PlanEstudios.normalizarCarrera(
                usuario.getCarrera()
        );

        if (carrera == null ||
                !PlanEstudios.tienePensum(carrera)) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una carrera válida " +
                            "desde Mi perfil."
            );
        }

        return carrera;
    }

    // Verificar propietario y carrera de la asignatura

    private Asignatura obtenerAsignatura(
            EntityManager em,
            Long id,
            Long usuarioId,
            String carrera) {

        Asignatura asignatura = em.find(
                Asignatura.class, id
        );

        if (asignatura == null ||
                !Objects.equals(
                        asignatura.getUsuario().getId(),
                        usuarioId
                ) ||
                !Objects.equals(
                        asignatura.getCarrera(),
                        carrera
                ) ||
                !asignatura.isActiva()) {

            throw new IllegalArgumentException(
                    "La asignatura no pertenece a tu " +
                            "carrera actual o no está disponible."
            );
        }

        return asignatura;
    }

    // Validar nombre

    private void validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la asignatura es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres."
            );
        }
    }

    // Validar duplicados dentro de la misma carrera

    private void validarDuplicado(
            EntityManager em,
            Long usuarioId,
            String carrera,
            String nombre,
            String periodo,
            Long excluirId) {

        String jpql =
                "SELECT COUNT(a) FROM Asignatura a " +
                        "WHERE a.usuario.id = :usuarioId " +
                        "AND a.carrera = :carrera " +
                        "AND LOWER(a.nombre) = LOWER(:nombre) " +
                        "AND LOWER(TRIM(COALESCE(a.periodo, ''))) = " +
                        "LOWER(:periodo) " +
                        "AND a.activa = true";

        if (excluirId != null) {

            jpql += " AND a.id <> :excluirId";
        }

        var consulta = em.createQuery(jpql, Long.class);

        consulta.setParameter(
                "usuarioId", usuarioId
        );

        consulta.setParameter(
                "carrera", carrera
        );

        consulta.setParameter(
                "nombre", nombre.trim()
        );

        consulta.setParameter(
                "periodo",
                periodo == null ? "" : periodo.trim()
        );

        if (excluirId != null) {

            consulta.setParameter(
                    "excluirId", excluirId
            );
        }

        if (consulta.getSingleResult() > 0) {

            throw new IllegalArgumentException(
                    "Ya tienes esta asignatura registrada " +
                            "en la misma carrera y periodo académico."
            );
        }
    }
}