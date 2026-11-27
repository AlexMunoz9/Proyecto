package com.example.demo.dao;

import com.example.demo.model.Actividad;
import com.example.demo.util.JpaUtil;

import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;

public class DashboardDao {

    // Resumen general del estudiante

    public record Resumen(
            long asignaturas,
            long actividades,
            long pendientes,
            long entregadas,
            long calificadas,
            Double promedio,
            long noEntregadas,
            long entregasTardias,
            long tardiasSinCalificar,
            long vencidas,
            long alertas,
            double puntosEvaluados,
            double puntosObtenidos,
            double puntosPerdidos
    ) {

        public Resumen(
                long asignaturas,
                long actividades,
                long pendientes,
                long entregadas,
                long calificadas,
                Double promedio) {

            this(
                    asignaturas,
                    actividades,
                    pendientes,
                    entregadas,
                    calificadas,
                    promedio,
                    0, 0, 0, 0, 0,
                    0, 0, 0
            );
        }
    }

    // Opciones del filtro de asignaturas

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

    // Rendimiento académico por asignatura

    public record Rendimiento(
            Long id,
            String asignatura,
            double corte1,
            double corte2,
            double corte3,
            double disponibles,
            double perdidos
    ) {

        public Rendimiento(
                Long id,
                String asignatura,
                double corte1,
                double corte2,
                double corte3) {

            this(
                    id,
                    asignatura,
                    corte1,
                    corte2,
                    corte3,
                    Math.max(
                            0,
                            300 - corte1 - corte2 - corte3
                    ),
                    0
            );
        }

        public double total() {

            return corte1 + corte2 + corte3;
        }

        public double faltantes() {

            return Math.max(
                    0,
                    210 - total()
            );
        }

        public double progreso() {

            return Math.min(
                    1.0,
                    total() / 210.0
            );
        }

        public double maximoAlcanzable() {

            return total() + disponibles;
        }

        public double porcentajeNecesario() {

            if (faltantes() == 0) {

                return 0;
            }

            if (disponibles <= 0) {

                return Double.POSITIVE_INFINITY;
            }

            return faltantes() / disponibles * 100;
        }

        public String estadoAcademico() {

            if (faltantes() <= 0.000001) {

                return "Meta alcanzada";
            }

            if (faltantes() > disponibles + 0.000001) {

                return "Imposible aprobar";
            }

            double porcentaje = porcentajeNecesario();

            if (porcentaje < 60) {

                return "Situación favorable";
            }

            if (porcentaje < 80) {

                return "Precaución";
            }

            return "Riesgo alto";
        }

        public boolean tieneAlerta() {

            String estado = estadoAcademico();

            return estado.equals("Precaución")
                    || estado.equals("Riesgo alto")
                    || estado.equals("Imposible aprobar");
        }
    }

    // Listar asignaturas de la carrera actual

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
                            AND s.carrera = s.usuario.carrera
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

    // Obtener resumen sin filtros

    public Resumen obtenerResumen(Long usuarioId) {

        return obtenerResumen(
                usuarioId,
                null,
                null
        );
    }

    // Obtener resumen de la carrera actual con filtros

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
                            AND s.carrera = s.usuario.carrera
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

            List<Actividad> actividades = em.createQuery(
                            """
                            SELECT a
                            FROM Actividad a
                            JOIN FETCH a.corte c
                            JOIN FETCH c.asignatura s
                            WHERE s.usuario.id = :usuarioId
                            AND s.carrera = s.usuario.carrera
                            AND s.activa = true
                            AND (:semestre IS NULL
                                 OR s.semestre = :semestre)
                            AND (:asignaturaId IS NULL
                                 OR s.id = :asignaturaId)
                            """,
                            Actividad.class
                    )
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("semestre", semestre)
                    .setParameter("asignaturaId", asignaturaId)
                    .getResultList();

            long pendientes = 0;
            long entregadas = 0;
            long calificadas = 0;
            long noEntregadas = 0;
            long entregasTardias = 0;
            long tardiasSinCalificar = 0;
            long vencidas = 0;

            double puntosEvaluados = 0;
            double puntosObtenidos = 0;
            double puntosPerdidos = 0;

            for (Actividad actividad : actividades) {

                // Contabilizar estados

                switch (actividad.getEstado()) {

                    case PENDIENTE -> pendientes++;

                    case ENTREGADA -> entregadas++;

                    case CALIFICADA -> calificadas++;

                    case NO_ENTREGADA -> noEntregadas++;

                    case ENTREGA_TARDIA ->
                            tardiasSinCalificar++;
                }

                // Conservar historial de entregas tardías

                if (actividad.isEntregaTardia()) {

                    entregasTardias++;
                }

                // Detectar actividades vencidas

                if (actividad.isVencida()
                        && !actividad.getCorte().isCerrado()) {

                    vencidas++;
                }

                // Calcular rendimiento académico

                Double valor =
                        actividad.getPuntosMaximos();

                if (valor == null || valor <= 0) {

                    continue;
                }

                if (actividad.isNoEntregada()) {

                    puntosEvaluados += valor;

                    puntosPerdidos += valor;

                } else if (
                        actividad.getEstado()
                                == Actividad.Estado.CALIFICADA
                                && actividad.getPuntosObtenidos() != null) {

                    double nota =
                            actividad.getPuntosObtenidos();

                    puntosEvaluados += valor;

                    puntosObtenidos += nota;

                    puntosPerdidos += Math.max(
                            0,
                            valor - nota
                    );
                }
            }

            Double promedio = null;

            if (puntosEvaluados > 0) {

                promedio =
                        puntosObtenidos
                                / puntosEvaluados
                                * 100;
            }

            // Calcular alertas de la carrera actual

            List<Rendimiento> rendimientos =
                    obtenerRendimiento(
                            usuarioId,
                            semestre,
                            asignaturaId
                    );

            long alertas = rendimientos.stream()
                    .filter(Rendimiento::tieneAlerta)
                    .count();

            return new Resumen(
                    asignaturas,
                    actividades.size(),
                    pendientes,
                    entregadas,
                    calificadas,
                    promedio,
                    noEntregadas,
                    entregasTardias,
                    tardiasSinCalificar,
                    vencidas,
                    alertas,
                    puntosEvaluados,
                    puntosObtenidos,
                    puntosPerdidos
            );

        } finally {

            em.close();
        }
    }

    // Obtener rendimiento sin filtros

    public List<Rendimiento> obtenerRendimiento(
            Long usuarioId) {

        return obtenerRendimiento(
                usuarioId,
                null,
                null
        );
    }

    // Obtener rendimiento de la carrera actual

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
                            AND s.carrera = s.usuario.carrera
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

            CorteDao corteDao = new CorteDao();

            List<Rendimiento> resultado =
                    new ArrayList<>();

            for (Object[] asignatura : asignaturas) {

                Long id = (Long) asignatura[0];

                String nombre = (String) asignatura[1];

                double corte1 = 0;
                double corte2 = 0;
                double corte3 = 0;

                double disponibles = 0;
                double perdidos = 0;

                var cortes = corteDao.listar(
                        id,
                        usuarioId
                );

                for (var corte : cortes) {

                    CorteDao.ResumenCorte resumen =
                            corteDao.obtenerResumen(
                                    corte.getId(),
                                    usuarioId
                            );

                    double puntos =
                            resumen.puntosAcumulados();

                    switch (corte.getNumero()) {

                        case 1 -> corte1 = puntos;

                        case 2 -> corte2 = puntos;

                        case 3 -> corte3 = puntos;
                    }

                    disponibles +=
                            resumen.puntosDisponibles();

                    perdidos +=
                            resumen.puntosPerdidos();
                }

                resultado.add(
                        new Rendimiento(
                                id,
                                nombre,
                                corte1,
                                corte2,
                                corte3,
                                disponibles,
                                perdidos
                        )
                );
            }

            return resultado;

        } finally {

            em.close();
        }
    }

    // Obtener cantidad de alertas académicas

    public long contarAlertas(Long usuarioId) {

        return obtenerRendimiento(usuarioId)
                .stream()
                .filter(Rendimiento::tieneAlerta)
                .count();
    }

    // Obtener asignaturas en riesgo

    public List<Rendimiento> listarAsignaturasEnRiesgo(
            Long usuarioId) {

        return obtenerRendimiento(usuarioId)
                .stream()
                .filter(Rendimiento::tieneAlerta)
                .toList();
    }
}