package com.example.demo.dao;

import com.example.demo.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;

public class DashboardDao {

    public record Resumen(
            long asignaturas,
            long actividades,
            long pendientes,
            long entregadas,
            long calificadas,
            Double promedio
    ) {}

    public record OpcionAsignatura(
            Long id,
            String nombre,
            Integer semestre,
            String periodo
    ) {

        @Override
        public String toString() {

            return nombre
                    + (periodo == null || periodo.isBlank()
                    ? ""
                    : " - " + periodo);
        }
    }

    public record Rendimiento(
            Long id,
            String asignatura,
            double corte1,
            double corte2,
            double corte3
    ) {

        public double total() {
            return corte1 + corte2 + corte3;
        }

        public double faltantes() {
            return Math.max(0, 210 - total());
        }

        public double progreso() {
            return Math.min(1.0, total() / 210.0);
        }
    }

    public List<OpcionAsignatura> listarAsignaturas(
            Long usuarioId,
            Integer semestre) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            List<Object[]> filas = em.createQuery(
                            """
                            SELECT s.id, s.nombre,
                                   s.semestre, s.periodo
                            FROM Asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            ORDER BY s.nombre, s.id
                            """,
                            Object[].class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .getResultList();

            List<OpcionAsignatura> resultado =
                    new ArrayList<>();

            for (Object[] fila : filas) {

                resultado.add(
                        new OpcionAsignatura(
                                (Long) fila[0],
                                (String) fila[1],
                                (Integer) fila[2],
                                (String) fila[3]
                        )
                );
            }

            return resultado;

        } finally {

            em.close();
        }
    }

    public Resumen obtenerResumen(Long usuarioId) {

        return obtenerResumen(
                usuarioId,
                null,
                null
        );
    }

    public Resumen obtenerResumen(
            Long usuarioId,
            Integer semestre,
            Long asignaturaId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            Long asignaturas = em.createQuery(
                            """
                            SELECT COUNT(s)
                            FROM Asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            AND (:asignaturaId IS NULL
                                 OR s.id = :asignaturaId)
                            """,
                            Long.class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .setParameter("asignaturaId", asignaturaId)
                    .getSingleResult();

            List<Object[]> estados = em.createQuery(
                            """
                            SELECT a.estado, COUNT(a)
                            FROM Actividad a
                            JOIN a.corte c
                            JOIN c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            AND (:asignaturaId IS NULL
                                 OR s.id = :asignaturaId)
                            GROUP BY a.estado
                            """,
                            Object[].class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .setParameter("asignaturaId", asignaturaId)
                    .getResultList();

            long pendientes = 0;
            long entregadas = 0;
            long calificadas = 0;

            for (Object[] fila : estados) {

                String estado = fila[0].toString();

                long cantidad =
                        ((Number) fila[1]).longValue();

                switch (estado) {

                    case "PENDIENTE" ->
                            pendientes = cantidad;

                    case "ENTREGADA" ->
                            entregadas = cantidad;

                    case "CALIFICADA" ->
                            calificadas = cantidad;
                }
            }

            Object[] puntos = em.createQuery(
                            """
                            SELECT SUM(a.puntosObtenidos),
                                   SUM(a.puntosMaximos)
                            FROM Actividad a
                            JOIN a.corte c
                            JOIN c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            AND (:asignaturaId IS NULL
                                 OR s.id = :asignaturaId)
                            AND a.puntosObtenidos IS NOT NULL
                            AND a.puntosMaximos > 0
                            """,
                            Object[].class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .setParameter("asignaturaId", asignaturaId)
                    .getSingleResult();

            Double promedio = null;

            if (puntos[0] != null && puntos[1] != null) {

                double obtenidos =
                        ((Number) puntos[0]).doubleValue();

                double posibles =
                        ((Number) puntos[1]).doubleValue();

                if (posibles > 0) {

                    promedio =
                            obtenidos / posibles * 100;
                }
            }

            return new Resumen(
                    asignaturas,
                    pendientes + entregadas + calificadas,
                    pendientes,
                    entregadas,
                    calificadas,
                    promedio
            );

        } finally {

            em.close();
        }
    }

    public List<Rendimiento> obtenerRendimiento(
            Long usuarioId) {

        return obtenerRendimiento(
                usuarioId,
                null,
                null
        );
    }

    public List<Rendimiento> obtenerRendimiento(
            Long usuarioId,
            Integer semestre,
            Long asignaturaId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            List<Object[]> asignaturas = em.createQuery(
                            """
                            SELECT s.id, s.nombre
                            FROM Asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            AND (:asignaturaId IS NULL
                                 OR s.id = :asignaturaId)
                            ORDER BY s.nombre, s.id
                            """,
                            Object[].class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .setParameter("asignaturaId", asignaturaId)
                    .getResultList();

            List<Object[]> notas = em.createQuery(
                            """
                            SELECT s.id, c.numero,
                                   SUM(a.puntosObtenidos)
                            FROM Actividad a
                            JOIN a.corte c
                            JOIN c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            AND (:asignaturaId IS NULL
                                 OR s.id = :asignaturaId)
                            AND a.puntosObtenidos IS NOT NULL
                            GROUP BY s.id, c.numero
                            """,
                            Object[].class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .setParameter("asignaturaId", asignaturaId)
                    .getResultList();

            List<Rendimiento> resultado =
                    new ArrayList<>();

            for (Object[] asignatura : asignaturas) {

                Long id = (Long) asignatura[0];

                String nombre = (String) asignatura[1];

                double corte1 = 0;
                double corte2 = 0;
                double corte3 = 0;

                for (Object[] fila : notas) {

                    if (!id.equals(fila[0])) {
                        continue;
                    }

                    int numero =
                            ((Number) fila[1]).intValue();

                    double puntos = fila[2] == null
                            ? 0
                            : ((Number) fila[2]).doubleValue();

                    switch (numero) {

                        case 1 -> corte1 = puntos;

                        case 2 -> corte2 = puntos;

                        case 3 -> corte3 = puntos;
                    }
                }

                resultado.add(
                        new Rendimiento(
                                id,
                                nombre,
                                corte1,
                                corte2,
                                corte3
                        )
                );
            }

            return resultado;

        } finally {

            em.close();
        }
    }
}