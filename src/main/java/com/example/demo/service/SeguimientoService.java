package com.example.demo.service;

import com.example.demo.dao.ActividadDao;
import com.example.demo.dao.CorteDao;
import com.example.demo.dao.DashboardDao;
import com.example.demo.model.Actividad;
import com.example.demo.model.AlertaAcademica;
import com.example.demo.model.Corte;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SeguimientoService {

    private final CalculadoraNotas calculadora =
            new CalculadoraNotas();

    private final DashboardDao dashboardDao =
            new DashboardDao();

    private final CorteDao corteDao =
            new CorteDao();

    private final ActividadDao actividadDao =
            new ActividadDao();

    public record ResumenCorte(
            int numero,
            double obtenidos,
            double evaluados,
            double disponibles,
            boolean cerrado,
            long actividades,
            long calificadas
    ) {}

    public record ResumenAsignatura(
            Long id,
            String nombre,
            List<ResumenCorte> cortes,
            double acumulado,
            double evaluados,
            double disponibles,
            Double rendimiento,
            double progreso,
            AlertaAcademica alerta
    ) {}

    // Consultar las asignaturas del usuario

    public List<DashboardDao.OpcionAsignatura> listarAsignaturas(
            Long usuarioId,
            Integer semestre) {

        Objects.requireNonNull(usuarioId);

        return dashboardDao.listarAsignaturas(
                usuarioId,
                semestre
        );
    }

    // Consultar el rendimiento de una asignatura

    public ResumenAsignatura obtenerSeguimiento(
            Long usuarioId,
            Long asignaturaId) {

        Objects.requireNonNull(usuarioId);
        Objects.requireNonNull(asignaturaId);

        DashboardDao.OpcionAsignatura asignatura =
                listarAsignaturas(usuarioId, null)
                        .stream()
                        .filter(a -> asignaturaId.equals(a.id()))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Asignatura no encontrada."
                                )
                        );

        List<Corte> cortes =
                corteDao.listar(asignaturaId, usuarioId);

        List<ResumenCorte> resumenes = new ArrayList<>();

        double acumulado = 0;
        double evaluados = 0;
        double disponibles = 0;

        int cortesPendientes = 0;

        for (Corte corte : cortes) {

            List<Actividad> actividades =
                    actividadDao.listar(
                            corte.getId(),
                            usuarioId
                    );

            double puntosObtenidos = 0;
            double puntosEvaluados = 0;

            long calificadas = 0;

            for (Actividad actividad : actividades) {

                Double nota = actividad.getPuntosObtenidos();

                Double maximo = actividad.getPuntosMaximos();

                if (nota != null && maximo != null) {

                    puntosObtenidos += nota;
                    puntosEvaluados += maximo;

                    calificadas++;
                }
            }

            double puntosDisponibles =
                    calculadora.calcularPuntosDisponibles(
                            puntosEvaluados,
                            corte.isCerrado()
                    );

            if (!corte.isCerrado()
                    && puntosDisponibles > 0.000001) {

                cortesPendientes++;
            }

            acumulado += puntosObtenidos;
            evaluados += puntosEvaluados;
            disponibles += puntosDisponibles;

            resumenes.add(
                    new ResumenCorte(
                            corte.getNumero(),
                            puntosObtenidos,
                            puntosEvaluados,
                            puntosDisponibles,
                            corte.isCerrado(),
                            actividades.size(),
                            calificadas
                    )
            );
        }

        Double rendimiento = evaluados > 0
                ? calculadora.calcularRendimiento(
                acumulado,
                evaluados
        )
                : null;

        AlertaAcademica alerta = generarAlerta(
                acumulado,
                disponibles,
                cortesPendientes
        );

        return new ResumenAsignatura(
                asignatura.id(),
                asignatura.nombre(),
                List.copyOf(resumenes),
                acumulado,
                evaluados,
                disponibles,
                rendimiento,
                calculadora.calcularProgreso(acumulado),
                alerta
        );
    }

    // Consultar todas las asignaturas

    public List<ResumenAsignatura> obtenerSeguimientos(
            Long usuarioId,
            Integer semestre,
            Long asignaturaId) {

        List<ResumenAsignatura> resultado =
                new ArrayList<>();

        for (DashboardDao.OpcionAsignatura asignatura :
                listarAsignaturas(usuarioId, semestre)) {

            if (asignaturaId != null
                    && !asignaturaId.equals(asignatura.id())) {

                continue;
            }

            resultado.add(
                    obtenerSeguimiento(
                            usuarioId,
                            asignatura.id()
                    )
            );
        }

        return resultado;
    }

    // Contar las alertas del Dashboard

    public long contarAlertas(
            Long usuarioId,
            Integer semestre,
            Long asignaturaId) {

        return obtenerSeguimientos(
                usuarioId,
                semestre,
                asignaturaId
        ).stream()
                .filter(r -> r.alerta().esAlerta())
                .count();
    }

    // Calcular los puntos acumulados

    public double obtenerPuntosAcumulados(
            Number primerCorte,
            Number segundoCorte,
            Number tercerCorte) {

        return calculadora.calcularPuntosAcumulados(
                primerCorte,
                segundoCorte,
                tercerCorte
        );
    }

    public double obtenerPuntosNecesarios(double acumulado) {

        return calculadora.calcularPuntosNecesarios(
                acumulado
        );
    }

    public double obtenerPromedio(
            Number primerCorte,
            Number segundoCorte,
            Number tercerCorte) {

        return calculadora.calcularPromedio(
                primerCorte,
                segundoCorte,
                tercerCorte
        );
    }

    // Generar alertas a partir de notas completas

    public AlertaAcademica generarAlerta(
            Number primerCorte,
            Number segundoCorte,
            Number tercerCorte) {

        double acumulado = obtenerPuntosAcumulados(
                primerCorte,
                segundoCorte,
                tercerCorte
        );

        int pendientes = 0;

        if (primerCorte == null) pendientes++;
        if (segundoCorte == null) pendientes++;
        if (tercerCorte == null) pendientes++;

        return generarAlerta(
                acumulado,
                pendientes * 100.0,
                pendientes
        );
    }

    // Generar alertas con los puntos disponibles reales

    public AlertaAcademica generarAlerta(
            double acumulado,
            double disponibles,
            int cortesPendientes) {

        double necesarios =
                calculadora.calcularPuntosNecesarios(
                        acumulado
                );

        String estado;
        String descripcion;

        if (necesarios <= 0.000001) {

            estado = "Meta alcanzada";

            descripcion =
                    "Ya alcanzaste los 210 puntos "
                            + "necesarios para aprobar.";

        } else if (!calculadora.puedeAprobar(
                acumulado,
                disponibles)) {

            estado = "Imposible aprobar";

            descripcion = String.format(
                    "Necesitas %.2f puntos, pero solamente "
                            + "puedes conseguir %.2f puntos adicionales "
                            + "con las condiciones actuales.",
                    necesarios,
                    disponibles
            );

        } else {

            double porcentaje =
                    calculadora.calcularPorcentajeNecesario(
                            acumulado,
                            disponibles
                    );

            if (porcentaje < 60) {

                estado = "Situación favorable";

                descripcion = String.format(
                        "Necesitas conseguir %.2f puntos "
                                + "de los %.2f disponibles.",
                        necesarios,
                        disponibles
                );

            } else if (porcentaje < 80) {

                estado = "Precaución";

                descripcion = String.format(
                        "Necesitas obtener el %.1f%% "
                                + "de los puntos disponibles. "
                                + "Debes mantener un buen rendimiento.",
                        porcentaje
                );

            } else {

                estado = "Riesgo alto";

                descripcion = String.format(
                        "Necesitas obtener el %.1f%% "
                                + "de los puntos disponibles "
                                + "para alcanzar la meta.",
                        porcentaje
                );
            }
        }

        return new AlertaAcademica(
                estado,
                necesarios,
                cortesPendientes,
                disponibles,
                descripcion
        );
    }

    public boolean estaAprobada(double acumulado) {

        return calculadora.metaAlcanzada(acumulado);
    }

    public boolean estaEnRiesgo(
            Number primerCorte,
            Number segundoCorte,
            Number tercerCorte) {

        return generarAlerta(
                primerCorte,
                segundoCorte,
                tercerCorte
        ).esRiesgoAlto();
    }
}