package com.example.demo.dao;

import com.example.demo.model.Actividad;
import com.example.demo.model.Corte;
import com.example.demo.util.JpaUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ActividadDao {

    // Consultar actividades de un corte

    public List<Actividad> listar(
            Long corteId,
            Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            """
                            SELECT a FROM Actividad a
                            WHERE a.corte.id = :corteId
                            AND a.corte.asignatura.usuario.id = :usuarioId
                            AND a.corte.asignatura.carrera =
                                a.corte.asignatura.usuario.carrera
                            AND a.corte.asignatura.activa = true
                            ORDER BY a.fechaEntrega, a.nombre
                            """,
                            Actividad.class
                    )
                    .setParameter("corteId", corteId)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Consultar actividades de la carrera actual

    public List<Actividad> listarTodas(Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            """
                            SELECT a FROM Actividad a
                            JOIN FETCH a.corte c
                            JOIN FETCH c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.carrera = s.usuario.carrera
                            AND s.activa = true
                            ORDER BY s.nombre, c.numero, a.nombre
                            """,
                            Actividad.class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Consultar actividades de una asignatura

    public List<Actividad> listarPorAsignatura(
            Long asignaturaId,
            Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            """
                            SELECT a FROM Actividad a
                            JOIN FETCH a.corte c
                            JOIN FETCH c.asignatura s
                            WHERE s.id = :asignaturaId
                            AND s.usuario.id = :usuarioId
                            AND s.carrera = s.usuario.carrera
                            AND s.activa = true
                            ORDER BY c.numero, a.fechaEntrega, a.nombre
                            """,
                            Actividad.class
                    )
                    .setParameter("asignaturaId", asignaturaId)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Consultar actividades por estado

    public List<Actividad> listarPorEstado(
            Long usuarioId,
            Actividad.Estado estado) {

        if (estado == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar un estado."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            """
                            SELECT a FROM Actividad a
                            JOIN FETCH a.corte c
                            JOIN FETCH c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.carrera = s.usuario.carrera
                            AND s.activa = true
                            AND a.estado = :estado
                            ORDER BY a.fechaEntrega, a.nombre
                            """,
                            Actividad.class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("estado", estado)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Consultar actividades no entregadas

    public List<Actividad> listarNoEntregadas(
            Long usuarioId) {

        return listarPorEstado(
                usuarioId,
                Actividad.Estado.NO_ENTREGADA
        );
    }

    // Consultar entregas tardías

    public List<Actividad> listarEntregasTardias(
            Long usuarioId) {

        return listarTodas(usuarioId)
                .stream()
                .filter(Actividad::isEntregaTardia)
                .toList();
    }

    // Consultar actividades vencidas

    public List<Actividad> listarVencidas(
            Long usuarioId) {

        return listarTodas(usuarioId)
                .stream()
                .filter(Actividad::isVencida)
                .filter(a -> !a.getCorte().isCerrado())
                .toList();
    }

    // Consultar próximas entregas

    public List<Actividad> listarProximasEntregas(
            Long usuarioId,
            int dias) {

        if (dias < 0) {

            throw new IllegalArgumentException(
                    "La cantidad de días no puede ser negativa."
            );
        }

        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(dias);

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            """
                            SELECT a FROM Actividad a
                            JOIN FETCH a.corte c
                            JOIN FETCH c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.carrera = s.usuario.carrera
                            AND s.activa = true
                            AND c.cerrado = false
                            AND a.estado = :estado
                            AND a.fechaEntrega BETWEEN :hoy AND :limite
                            ORDER BY a.fechaEntrega, a.nombre
                            """,
                            Actividad.class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter(
                            "estado",
                            Actividad.Estado.PENDIENTE
                    )
                    .setParameter("hoy", hoy)
                    .setParameter("limite", limite)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Registrar actividad

    public Actividad registrar(
            Long usuarioId,
            Long corteId,
            String nombre,
            String descripcion,
            Actividad.Tipo tipo,
            Double puntosMaximos,
            LocalDate fechaEntrega) {

        EntityManager em = JpaUtil.getEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            validarNombre(nombre);
            validarTipo(tipo);

            Corte corte = obtenerCorte(
                    em,
                    corteId,
                    usuarioId
            );

            validarLimite(
                    em,
                    corteId,
                    puntosMaximos,
                    null
            );

            Actividad actividad = new Actividad(
                    nombre.trim(),
                    tipo,
                    puntosMaximos,
                    corte
            );

            actividad.setDescripcion(descripcion);
            actividad.setFechaEntrega(fechaEntrega);

            em.persist(actividad);

            tx.commit();

            return actividad;

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Actualizar actividad

    public void actualizar(
            Long actividadId,
            Long usuarioId,
            String nombre,
            String descripcion,
            Actividad.Tipo tipo,
            Double puntosMaximos,
            LocalDate fechaEntrega) {

        EntityManager em = JpaUtil.getEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            validarNombre(nombre);
            validarTipo(tipo);

            Actividad actividad = obtenerActividad(
                    em,
                    actividadId,
                    usuarioId
            );

            validarLimite(
                    em,
                    actividad.getCorte().getId(),
                    puntosMaximos,
                    actividadId
            );

            actividad.setNombre(nombre.trim());
            actividad.setDescripcion(descripcion);
            actividad.setTipo(tipo);
            actividad.setPuntosMaximos(puntosMaximos);
            actividad.setFechaEntrega(fechaEntrega);

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Registrar calificación

    public void calificar(
            Long actividadId,
            Long usuarioId,
            Double nota) {

        EntityManager em = JpaUtil.getEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            Actividad actividad = obtenerActividad(
                    em,
                    actividadId,
                    usuarioId
            );

            if (actividad.isNoEntregada()) {

                throw new IllegalArgumentException(
                        "La actividad está marcada como no entregada. "
                                + "Cambia su estado antes de calificarla."
                );
            }

            actividad.setPuntosObtenidos(nota);

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Cambiar estado de una actividad

    public void cambiarEstado(
            Long actividadId,
            Long usuarioId,
            Actividad.Estado estado) {

        if (estado == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar un estado."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            Actividad actividad = obtenerActividad(
                    em,
                    actividadId,
                    usuarioId
            );

            // Conservar la nota si el estado no cambia

            if (actividad.getEstado() == estado) {

                tx.commit();

                return;
            }

            actividad.setEstado(estado);

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Marcar actividad como no entregada

    public void marcarNoEntregada(
            Long actividadId,
            Long usuarioId) {

        cambiarEstado(
                actividadId,
                usuarioId,
                Actividad.Estado.NO_ENTREGADA
        );
    }

    // Marcar actividad como entrega tardía

    public void marcarEntregaTardia(
            Long actividadId,
            Long usuarioId) {

        cambiarEstado(
                actividadId,
                usuarioId,
                Actividad.Estado.ENTREGA_TARDIA
        );
    }

    // Eliminar actividad

    public void eliminar(
            Long actividadId,
            Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            Actividad actividad = obtenerActividad(
                    em,
                    actividadId,
                    usuarioId
            );

            em.remove(actividad);

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {

            em.close();
        }
    }

    // Verificar propietario y carrera del corte

    private Corte obtenerCorte(
            EntityManager em,
            Long corteId,
            Long usuarioId) {

        Corte corte = em.find(
                Corte.class,
                corteId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (corte == null) {

            throw new IllegalArgumentException(
                    "El corte no existe."
            );
        }

        var asignatura = corte.getAsignatura();

        var usuario = asignatura.getUsuario();

        if (!Objects.equals(
                usuario.getId(),
                usuarioId
        )
                || !asignatura.isActiva()
                || asignatura.getCarrera() == null
                || !Objects.equals(
                asignatura.getCarrera(),
                usuario.getCarrera()
        )) {

            throw new IllegalArgumentException(
                    "No tienes acceso a este corte "
                            + "desde tu carrera actual."
            );
        }

        if (corte.isCerrado()) {

            throw new IllegalArgumentException(
                    "El corte está cerrado."
            );
        }

        return corte;
    }

    // Verificar propietario y carrera de la actividad

    private Actividad obtenerActividad(
            EntityManager em,
            Long actividadId,
            Long usuarioId) {

        Actividad actividad = em.find(
                Actividad.class,
                actividadId
        );

        if (actividad == null) {

            throw new IllegalArgumentException(
                    "La actividad no existe."
            );
        }

        obtenerCorte(
                em,
                actividad.getCorte().getId(),
                usuarioId
        );

        em.refresh(actividad);

        return actividad;
    }

    // Validar nombre

    private void validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la actividad es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar 150 caracteres."
            );
        }
    }

    // Validar tipo de actividad

    private void validarTipo(Actividad.Tipo tipo) {

        if (tipo == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar un tipo de actividad."
            );
        }
    }

    // Validar puntos máximos por corte

    private void validarLimite(
            EntityManager em,
            Long corteId,
            Double puntosMaximos,
            Long actividadId) {

        if (puntosMaximos == null) {
            return;
        }

        if (!Double.isFinite(puntosMaximos)
                || puntosMaximos < 0
                || puntosMaximos > 100) {

            throw new IllegalArgumentException(
                    "Los puntos deben estar entre 0 y 100."
            );
        }

        String jpql = """
                SELECT SUM(a.puntosMaximos)
                FROM Actividad a
                WHERE a.corte.id = :corteId
                """;

        if (actividadId != null) {

            jpql += " AND a.id <> :actividadId";
        }

        var consulta = em.createQuery(
                jpql,
                Double.class
        );

        consulta.setParameter("corteId", corteId);

        if (actividadId != null) {

            consulta.setParameter(
                    "actividadId",
                    actividadId
            );
        }

        Double suma = consulta.getSingleResult();

        double acumulado = suma == null ? 0 : suma;

        if (acumulado + puntosMaximos > 100.000001) {

            throw new IllegalArgumentException(
                    "Las actividades superarían los 100 "
                            + "puntos del corte. Puntos disponibles: "
                            + (100 - acumulado)
            );
        }
    }
}