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

    // Resumen académico de un corte

    public record ResumenCorte(
            int numero,
            double obtenidos,
            double evaluados,
            double disponibles,
            boolean cerrado,
            long actividades,
            long calificadas,
            double registrados,
            double perdidos,
            double sinRegistrar,
            long pendientes,
            long entregadas,
            long noEntregadas,
            long entregasTardias,
            long vencidas
    ) {

        public double maximoAlcanzable() {

            return obtenidos + disponibles;
        }

        public Double rendimiento() {

            if (evaluados <= 0) {

                return null;
            }

            return obtenidos / evaluados * 100;
        }
    }

    // Resumen académico de una asignatura

    public record ResumenAsignatura(
            Long id,
            String nombre,
            List<ResumenCorte> cortes,
            double acumulado,
            double evaluados,
            double disponibles,
            Double rendimiento,
            double progreso,
            AlertaAcademica alerta,
            double perdidos,
            double registrados,
            double puntosNoEntregados,
            long actividades,
            long calificadas,
            long pendientes,
            long entregadas,
            long noEntregadas,
            long entregasTardias,
            long vencidas,
            Double puntualidad,
            Double cumplimiento
    ) {

        public double maximoAlcanzable() {

            return acumulado + disponibles;
        }

        public double faltantes() {

            return Math.max(
                    0,
                    210.0 - acumulado
            );
        }

        public boolean metaAlcanzada() {

            return acumulado >= 210.0 - 0.000001;
        }
    }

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

                        .filter(a ->
                                asignaturaId.equals(a.id())
                        )

                        .findFirst()

                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Asignatura no encontrada."
                                )
                        );

        List<Corte> cortes =
                corteDao.listar(
                        asignaturaId,
                        usuarioId
                );

        List<ResumenCorte> resumenes =
                new ArrayList<>();

        List<Actividad> todasActividades =
                new ArrayList<>();

        double acumulado = 0;
        double evaluados = 0;
        double disponibles = 0;
        double perdidos = 0;
        double registrados = 0;

        int cortesPendientes = 0;

        long totalCalificadas = 0;
        long totalPendientes = 0;
        long totalEntregadas = 0;
        long totalNoEntregadas = 0;
        long totalTardias = 0;
        long totalVencidas = 0;

        for (Corte corte : cortes) {

            List<Actividad> actividades =
                    actividadDao.listar(
                            corte.getId(),
                            usuarioId
                    );

            todasActividades.addAll(actividades);

            // Calcular puntos obtenidos

            double puntosObtenidos =
                    calculadora.calcularPuntosActividades(
                            actividades
                    );

            // Calcular puntos evaluados

            double puntosEvaluados =
                    calculadora.calcularPuntosEvaluados(
                            actividades
                    );

            // Calcular puntos disponibles

            double puntosDisponibles =
                    calculadora.calcularPuntosDisponibles(
                            puntosEvaluados,
                            corte.isCerrado()
                    );

            // Calcular puntos perdidos

            double puntosPerdidos =
                    calculadora.calcularPuntosPerdidos(
                            actividades,
                            corte.isCerrado()
                    );

            // Calcular puntos registrados

            double puntosRegistrados =
                    calculadora.calcularPuntosRegistrados(
                            actividades
                    );

            double puntosSinRegistrar =
                    calculadora.calcularPuntosSinRegistrar(
                            actividades
                    );

            // Contabilizar actividades calificadas

            long calificadas =
                    calculadora.contarCalificadas(
                            actividades
                    );

            // Contabilizar actividades no entregadas

            long noEntregadas =
                    calculadora.contarNoEntregadas(
                            actividades
                    );

            // Contabilizar entregas tardías

            long entregasTardias =
                    calculadora.contarEntregasTardias(
                            actividades
                    );

            // Contabilizar actividades pendientes

            long pendientes = actividades.stream()

                    .filter(a ->
                            a.getEstado()
                                    == Actividad.Estado.PENDIENTE
                    )

                    .count();

            // Contabilizar entregadas sin calificar

            long entregadas = actividades.stream()

                    .filter(a ->
                            a.getEstado()
                                    == Actividad.Estado.ENTREGADA

                                    || a.getEstado()
                                    == Actividad.Estado.ENTREGA_TARDIA
                    )

                    .count();

            // Contabilizar actividades vencidas

            long vencidas = corte.isCerrado()

                    ? 0

                    : calculadora.contarVencidas(
                    actividades
            );

            // Verificar si quedan puntos disponibles

            if (!corte.isCerrado()
                    && puntosDisponibles > 0.000001) {

                cortesPendientes++;
            }

            acumulado += puntosObtenidos;
            evaluados += puntosEvaluados;
            disponibles += puntosDisponibles;
            perdidos += puntosPerdidos;
            registrados += puntosRegistrados;

            totalCalificadas += calificadas;
            totalPendientes += pendientes;
            totalEntregadas += entregadas;
            totalNoEntregadas += noEntregadas;
            totalTardias += entregasTardias;
            totalVencidas += vencidas;

            resumenes.add(
                    new ResumenCorte(
                            corte.getNumero(),
                            puntosObtenidos,
                            puntosEvaluados,
                            puntosDisponibles,
                            corte.isCerrado(),
                            actividades.size(),
                            calificadas,
                            puntosRegistrados,
                            puntosPerdidos,
                            puntosSinRegistrar,
                            pendientes,
                            entregadas,
                            noEntregadas,
                            entregasTardias,
                            vencidas
                    )
            );
        }

        // Calcular rendimiento general

        Double rendimiento = evaluados > 0

                ? calculadora.calcularRendimiento(
                acumulado,
                evaluados
        )

                : null;

        // Calcular puntos perdidos por no entregar

        double puntosNoEntregados =
                calculadora.calcularPuntosNoEntregados(
                        todasActividades
                );

        // Calcular puntualidad

        long actividadesEntregadas =
                totalEntregadas + totalCalificadas;

        Double puntualidad = actividadesEntregadas > 0

                ? calculadora.calcularPuntualidad(
                todasActividades
        )

                : null;

        // Calcular cumplimiento

        long actividadesResueltas =
                actividadesEntregadas + totalNoEntregadas;

        Double cumplimiento = actividadesResueltas > 0

                ? calculadora.calcularCumplimiento(
                todasActividades
        )

                : null;

        // Generar alerta académica

        AlertaAcademica alerta = generarAlerta(
                acumulado,
                disponibles,
                cortesPendientes
        );

        // Construir resumen de la asignatura

        return new ResumenAsignatura(
                asignatura.id(),
                asignatura.nombre(),
                List.copyOf(resumenes),
                acumulado,
                evaluados,
                disponibles,
                rendimiento,
                calculadora.calcularProgreso(acumulado),
                alerta,
                perdidos,
                registrados,
                puntosNoEntregados,
                todasActividades.size(),
                totalCalificadas,
                totalPendientes,
                totalEntregadas,
                totalNoEntregadas,
                totalTardias,
                totalVencidas,
                puntualidad,
                cumplimiento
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

    // Consultar todas las asignaturas sin filtros

    public List<ResumenAsignatura> obtenerSeguimientos(
            Long usuarioId) {

        return obtenerSeguimientos(
                usuarioId,
                null,
                null
        );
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
        )

                .stream()

                .filter(r -> r.alerta().esAlerta())

                .count();
    }

    // Consultar asignaturas en riesgo alto

    public List<ResumenAsignatura> obtenerAsignaturasEnRiesgo(
            Long usuarioId,
            Integer semestre,
            Long asignaturaId) {

        return obtenerSeguimientos(
                usuarioId,
                semestre,
                asignaturaId
        )

                .stream()

                .filter(r -> r.alerta().esRiesgoAlto())

                .toList();
    }

    // Consultar asignaturas con la meta alcanzada

    public List<ResumenAsignatura> obtenerAsignaturasAprobadas(
            Long usuarioId) {

        return obtenerSeguimientos(usuarioId)

                .stream()

                .filter(ResumenAsignatura::metaAlcanzada)

                .toList();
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

    // Calcular los puntos necesarios

    public double obtenerPuntosNecesarios(
            double acumulado) {

        return calculadora.calcularPuntosNecesarios(
                acumulado
        );
    }

    // Calcular promedio de los cortes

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

        if (primerCorte == null) {

            pendientes++;
        }

        if (segundoCorte == null) {

            pendientes++;
        }

        if (tercerCorte == null) {

            pendientes++;
        }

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

        if (cortesPendientes < 0
                || cortesPendientes > 3) {

            throw new IllegalArgumentException(
                    "La cantidad de cortes pendientes no es válida."
            );
        }

        double necesarios =
                calculadora.calcularPuntosNecesarios(
                        acumulado
                );

        String estado =
                calculadora.determinarEstadoAcademico(
                        acumulado,
                        disponibles
                );

        double porcentaje =
                calculadora.calcularPorcentajeNecesario(
                        acumulado,
                        disponibles
                );

        String descripcion;

        switch (estado) {

            case "Meta alcanzada" -> {

                descripcion =
                        "Ya alcanzaste los 210 puntos "
                                + "necesarios para aprobar. "
                                + "Continúa entregando tus actividades "
                                + "para mejorar tu nota final.";
            }

            case "Imposible aprobar" -> {

                descripcion = String.format(
                        "Necesitas %.2f puntos, pero solamente "
                                + "puedes conseguir %.2f puntos adicionales. "
                                + "Consulta con tu docente si existen "
                                + "opciones de recuperación.",
                        necesarios,
                        disponibles
                );
            }

            case "Situación favorable" -> {

                descripcion = String.format(
                        "Necesitas conseguir %.2f puntos "
                                + "de los %.2f disponibles. "
                                + "Mantén un buen rendimiento "
                                + "y entrega tus actividades a tiempo.",
                        necesarios,
                        disponibles
                );
            }

            case "Precaución" -> {

                descripcion = String.format(
                        "Necesitas obtener el %.1f%% "
                                + "de los puntos disponibles. "
                                + "Organiza tus actividades, evita "
                                + "perder puntos y prioriza "
                                + "las evaluaciones de mayor valor.",
                        porcentaje
                );
            }

            case "Riesgo alto" -> {

                descripcion = String.format(
                        "Necesitas obtener el %.1f%% "
                                + "de los puntos disponibles "
                                + "para alcanzar la meta. "
                                + "Debes mejorar tu rendimiento "
                                + "y evitar perder más puntos.",
                        porcentaje
                );
            }

            default -> {

                descripcion =
                        "Consulta tu seguimiento académico.";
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

    // Verificar si se alcanzó la meta

    public boolean estaAprobada(double acumulado) {

        return calculadora.metaAlcanzada(acumulado);
    }

    // Verificar si existe riesgo académico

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