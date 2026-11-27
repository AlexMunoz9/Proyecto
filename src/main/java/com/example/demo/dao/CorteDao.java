package com.example.demo.dao;

import com.example.demo.model.Corte;
import com.example.demo.util.JpaUtil;

import jakarta.persistence.EntityManager;
import java.util.List;

public class CorteDao {

    public List<Corte> listar(Long asignaturaId,
                              Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            "SELECT c FROM Corte c " +
                                    "WHERE c.asignatura.id = :asignaturaId " +
                                    "AND c.asignatura.usuario.id = :usuarioId " +
                                    "AND c.asignatura.activa = true " +
                                    "ORDER BY c.numero",
                            Corte.class
                    ).setParameter("asignaturaId", asignaturaId)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public double calcularPuntos(Long corteId,
                                 Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            Double total = em.createQuery(
                            "SELECT SUM(a.puntosObtenidos) " +
                                    "FROM Actividad a " +
                                    "WHERE a.corte.id = :corteId " +
                                    "AND a.corte.asignatura.usuario.id = :usuarioId " +
                                    "AND a.corte.asignatura.activa = true",
                            Double.class
                    ).setParameter("corteId", corteId)
                    .setParameter("usuarioId", usuarioId)
                    .getSingleResult();

            return total == null ? 0.0 : total;

        } finally {
            em.close();
        }
    }

    public void cambiarEstado(Long corteId,
                              Long usuarioId,
                              boolean cerrado) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Corte corte = em.find(Corte.class, corteId);

            if (corte == null ||
                    !corte.getAsignatura().getUsuario()
                            .getId().equals(usuarioId)
                    || !corte.getAsignatura().isActiva()) {

                throw new IllegalArgumentException(
                        "Corte no encontrado."
                );
            }

            if (cerrado) {

                Long pendientes = em.createQuery(
                                "SELECT COUNT(a) FROM Actividad a " +
                                        "WHERE a.corte.id = :corteId " +
                                        "AND (a.puntosMaximos IS NULL OR " +
                                        "(a.puntosMaximos > 0 AND " +
                                        "a.puntosObtenidos IS NULL))",
                                Long.class
                        ).setParameter("corteId", corteId)
                        .getSingleResult();

                if (pendientes > 0) {
                    throw new IllegalArgumentException(
                            "Existen actividades pendientes de calificar o valorar."
                    );
                }
            }

            corte.setCerrado(cerrado);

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
}