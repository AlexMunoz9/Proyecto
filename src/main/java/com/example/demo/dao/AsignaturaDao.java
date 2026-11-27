package com.example.demo.dao;

import com.example.demo.model.Asignatura;
import com.example.demo.model.Corte;
import com.example.demo.model.Usuario;
import com.example.demo.util.JpaUtil;

import jakarta.persistence.EntityManager;
import java.util.List;

public class AsignaturaDao {

    public List<Asignatura> listar(Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            "SELECT a FROM Asignatura a " +
                                    "WHERE a.usuario.id = :usuarioId " +
                                    "AND a.activa = true " +
                                    "ORDER BY a.semestre, a.nombre",
                            Asignatura.class
                    ).setParameter("usuarioId", usuarioId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public Asignatura registrar(
            Long usuarioId,
            String nombre,
            String docente,
            String periodo) {

        return registrar(
                usuarioId, nombre, docente, periodo, null
        );
    }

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

            Usuario usuario = em.find(
                    Usuario.class, usuarioId
            );

            if (usuario == null) {
                throw new IllegalArgumentException(
                        "Usuario no encontrado."
                );
            }

            validarDuplicado(
                    em, usuarioId, nombre, periodo, null
            );

            Asignatura asignatura = new Asignatura(
                    nombre.trim(),
                    docente,
                    periodo,
                    semestre,
                    usuario
            );

            em.persist(asignatura);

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

    public void actualizar(
            Long id,
            Long usuarioId,
            String nombre,
            String docente,
            String periodo) {

        actualizarInterno(
                id, usuarioId, nombre,
                docente, periodo, null, false
        );
    }

    public void actualizar(
            Long id,
            Long usuarioId,
            String nombre,
            String docente,
            String periodo,
            Integer semestre) {

        actualizarInterno(
                id, usuarioId, nombre,
                docente, periodo, semestre, true
        );
    }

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

            Asignatura asignatura = obtenerAsignatura(
                    em, id, usuarioId
            );

            validarDuplicado(
                    em, usuarioId, nombre, periodo, id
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

    public void eliminar(Long id, Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Asignatura asignatura = obtenerAsignatura(
                    em, id, usuarioId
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

    private Asignatura obtenerAsignatura(
            EntityManager em,
            Long id,
            Long usuarioId) {

        Asignatura asignatura = em.find(
                Asignatura.class, id
        );

        if (asignatura == null ||
                !asignatura.getUsuario().getId()
                        .equals(usuarioId)
                || !asignatura.isActiva()) {

            throw new IllegalArgumentException(
                    "Asignatura no encontrada."
            );
        }

        return asignatura;
    }

    private void validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la asignatura es obligatorio."
            );
        }
    }

    private void validarDuplicado(
            EntityManager em,
            Long usuarioId,
            String nombre,
            String periodo,
            Long excluirId) {

        String jpql =
                "SELECT COUNT(a) FROM Asignatura a " +
                        "WHERE a.usuario.id = :usuarioId " +
                        "AND LOWER(a.nombre) = LOWER(:nombre) " +
                        "AND LOWER(TRIM(COALESCE(a.periodo, ''))) = " +
                        "LOWER(:periodo) " +
                        "AND a.activa = true";

        if (excluirId != null) {
            jpql += " AND a.id <> :excluirId";
        }

        var consulta = em.createQuery(jpql, Long.class);

        consulta.setParameter("usuarioId", usuarioId);
        consulta.setParameter("nombre", nombre.trim());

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
                            "en el mismo periodo académico."
            );
        }
    }
}