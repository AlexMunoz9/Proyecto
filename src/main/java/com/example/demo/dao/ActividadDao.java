package com.example.demo.dao;

import com.example.demo.model.Actividad;
import com.example.demo.model.Corte;
import com.example.demo.util.JpaUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;

public class ActividadDao {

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

    // Consultar todas las actividades del usuario.

    public List<Actividad> listarTodas(Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            """
                            SELECT a FROM Actividad a
                            JOIN FETCH a.corte c
                            JOIN FETCH c.asignatura s
                            WHERE s.usuario.id = :usuarioId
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

    // Registrar actividad.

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

    // Actualizar actividad.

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

    // Registrar calificación.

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

    // Cambiar estado.

    public void cambiarEstado(
            Long actividadId,
            Long usuarioId,
            Actividad.Estado estado) {

        EntityManager em = JpaUtil.getEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            Actividad actividad = obtenerActividad(
                    em,
                    actividadId,
                    usuarioId
            );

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

    // Eliminar actividad.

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

    // Verificar que el corte pertenece al usuario.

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

        if (!corte.getAsignatura()
                .getUsuario()
                .getId()
                .equals(usuarioId)

                || !corte.getAsignatura().isActiva()) {

            throw new IllegalArgumentException(
                    "No tienes acceso a este corte."
            );
        }

        if (corte.isCerrado()) {

            throw new IllegalArgumentException(
                    "El corte está cerrado."
            );
        }

        return corte;
    }

    // Verificar que la actividad pertenece al usuario.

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

    // Validar el nombre.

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

    // Impedir que las actividades superen
    // los 100 puntos disponibles por corte.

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