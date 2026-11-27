package com.example.demo.service;

import com.example.demo.model.Actividad;

import java.util.List;

public class CalculadoraNotas {

    private static final double META_APROBACION = 210.0;
    private static final double MAXIMO_POR_CORTE = 100.0;
    private static final double MAXIMO_ASIGNATURA = 300.0;
    private static final double TOLERANCIA = 0.000001;

    // Calcular los puntos acumulados

    public double calcularPuntosAcumulados(Number... notas) {

        double acumulado = 0;

        for (Number nota : notas) {

            if (nota != null) {

                double valor = nota.doubleValue();

                validarNota(valor);

                acumulado += valor;
            }
        }

        return acumulado;
    }

    // Calcular los puntos acumulados de las actividades

    public double calcularPuntosActividades(
            List<Actividad> actividades) {

        double acumulado = 0;

        for (Actividad actividad : actividades) {

            if (actividad.isNoEntregada()) {

                continue;
            }

            if (actividad.getEstado()
                    == Actividad.Estado.CALIFICADA
                    && actividad.getPuntosObtenidos() != null) {

                acumulado += actividad.getPuntosObtenidos();
            }
        }

        return acumulado;
    }

    // Calcular los puntos registrados

    public double calcularPuntosRegistrados(
            List<Actividad> actividades) {

        double registrados = 0;

        for (Actividad actividad : actividades) {

            if (actividad.getPuntosMaximos() != null) {

                registrados += actividad.getPuntosMaximos();
            }
        }

        return registrados;
    }

    // Calcular los puntos evaluados

    public double calcularPuntosEvaluados(
            List<Actividad> actividades) {

        double evaluados = 0;

        for (Actividad actividad : actividades) {

            if (actividad.getPuntosMaximos() == null) {

                continue;
            }

            if (actividad.isEvaluada()) {

                evaluados += actividad.getPuntosMaximos();
            }
        }

        return evaluados;
    }

    // Calcular los puntos perdidos

    public double calcularPuntosPerdidos(
            List<Actividad> actividades) {

        double perdidos = 0;

        for (Actividad actividad : actividades) {

            perdidos += actividad.getPuntosPerdidos();
        }

        return perdidos;
    }

    // Calcular puntos perdidos por no entregar

    public double calcularPuntosNoEntregados(
            List<Actividad> actividades) {

        double perdidos = 0;

        for (Actividad actividad : actividades) {

            if (actividad.isNoEntregada()
                    && actividad.getPuntosMaximos() != null) {

                perdidos += actividad.getPuntosMaximos();
            }
        }

        return perdidos;
    }

    // Calcular puntos perdidos según las notas

    public double calcularPuntosPerdidos(
            double puntosObtenidos,
            double puntosEvaluados) {

        validarPuntos(puntosObtenidos);
        validarPuntos(puntosEvaluados);

        if (puntosObtenidos
                > puntosEvaluados + TOLERANCIA) {

            throw new IllegalArgumentException(
                    "Los puntos obtenidos superan los evaluados."
            );
        }

        return Math.max(
                0,
                puntosEvaluados - puntosObtenidos
        );
    }

    // Calcular los puntos necesarios para aprobar

    public double calcularPuntosNecesarios(
            double acumulado) {

        validarPuntos(acumulado);

        return Math.max(
                0,
                META_APROBACION - acumulado
        );
    }

    // Calcular el promedio de los cortes evaluados

    public double calcularPromedio(Number... notas) {

        double suma = 0;
        int cantidad = 0;

        for (Number nota : notas) {

            if (nota != null) {

                double valor = nota.doubleValue();

                validarNota(valor);

                suma += valor;

                cantidad++;
            }
        }

        if (cantidad == 0) {

            return 0.0;
        }

        return suma / cantidad;
    }

    // Calcular rendimiento según los puntos evaluados

    public double calcularRendimiento(
            double puntosObtenidos,
            double puntosEvaluados) {

        validarPuntos(puntosObtenidos);
        validarPuntos(puntosEvaluados);

        if (puntosObtenidos
                > puntosEvaluados + TOLERANCIA) {

            throw new IllegalArgumentException(
                    "Los puntos obtenidos superan los evaluados."
            );
        }

        if (puntosEvaluados == 0) {

            return 0.0;
        }

        return Math.min(
                100.0,
                puntosObtenidos / puntosEvaluados * 100
        );
    }

    // Calcular rendimiento directamente desde las actividades

    public double calcularRendimiento(
            List<Actividad> actividades) {

        double obtenidos =
                calcularPuntosActividades(actividades);

        double evaluados =
                calcularPuntosEvaluados(actividades);

        return calcularRendimiento(
                obtenidos,
                evaluados
        );
    }

    // Verificar si existen actividades evaluadas

    public boolean tieneEvaluaciones(
            List<Actividad> actividades) {

        return calcularPuntosEvaluados(actividades) > 0;
    }

    // Calcular los puntos disponibles de un corte

    public double calcularPuntosDisponibles(
            double puntosEvaluados,
            boolean cerrado) {

        validarNota(puntosEvaluados);

        if (cerrado) {

            return 0.0;
        }

        return Math.max(
                0,
                MAXIMO_POR_CORTE - puntosEvaluados
        );
    }

    // Calcular puntos disponibles desde las actividades

    public double calcularPuntosDisponibles(
            List<Actividad> actividades,
            boolean cerrado) {

        double evaluados =
                calcularPuntosEvaluados(actividades);

        return calcularPuntosDisponibles(
                evaluados,
                cerrado
        );
    }

    // Calcular puntos pendientes de evaluación

    public double calcularPuntosPendientes(
            List<Actividad> actividades) {

        double pendientes = 0;

        for (Actividad actividad : actividades) {

            pendientes += actividad.getPuntosDisponibles();
        }

        return pendientes;
    }

    // Calcular puntos todavía no registrados en un corte

    public double calcularPuntosSinRegistrar(
            List<Actividad> actividades) {

        double registrados =
                calcularPuntosRegistrados(actividades);

        return Math.max(
                0,
                MAXIMO_POR_CORTE - registrados
        );
    }

    // Calcular los puntos perdidos de un corte

    public double calcularPuntosPerdidos(
            List<Actividad> actividades,
            boolean cerrado) {

        if (cerrado) {

            return Math.max(
                    0,
                    MAXIMO_POR_CORTE
                            - calcularPuntosActividades(actividades)
            );
        }

        return calcularPuntosPerdidos(actividades);
    }

    // Calcular la máxima puntuación alcanzable

    public double calcularMaximoAlcanzable(
            double acumulado,
            double puntosDisponibles) {

        validarPuntos(acumulado);
        validarPuntos(puntosDisponibles);

        return acumulado + puntosDisponibles;
    }

    // Verificar si todavía es posible aprobar

    public boolean puedeAprobar(
            double acumulado,
            double puntosDisponibles) {

        validarPuntos(puntosDisponibles);

        return calcularPuntosNecesarios(acumulado)
                <= puntosDisponibles + TOLERANCIA;
    }

    // Verificar según la cantidad de cortes pendientes

    public boolean puedeAprobar(
            double acumulado,
            int cortesPendientes) {

        if (cortesPendientes < 0
                || cortesPendientes > 3) {

            throw new IllegalArgumentException(
                    "La cantidad de cortes pendientes no es válida."
            );
        }

        return puedeAprobar(
                acumulado,
                cortesPendientes * MAXIMO_POR_CORTE
        );
    }

    // Verificar si se alcanzó la meta académica

    public boolean metaAlcanzada(double acumulado) {

        validarPuntos(acumulado);

        return acumulado + TOLERANCIA
                >= META_APROBACION;
    }

    // Calcular el porcentaje de progreso

    public double calcularProgreso(double acumulado) {

        validarPuntos(acumulado);

        return Math.min(
                100.0,
                acumulado / META_APROBACION * 100
        );
    }

    // Calcular el porcentaje de puntos necesarios

    public double calcularPorcentajeNecesario(
            double acumulado,
            double puntosDisponibles) {

        validarPuntos(puntosDisponibles);

        double necesarios =
                calcularPuntosNecesarios(acumulado);

        if (necesarios <= TOLERANCIA) {

            return 0.0;
        }

        if (puntosDisponibles == 0) {

            return Double.POSITIVE_INFINITY;
        }

        return necesarios / puntosDisponibles * 100;
    }

    // Determinar el estado académico

    public String determinarEstadoAcademico(
            double acumulado,
            double puntosDisponibles) {

        validarPuntos(acumulado);
        validarPuntos(puntosDisponibles);

        if (metaAlcanzada(acumulado)) {

            return "Meta alcanzada";
        }

        if (!puedeAprobar(
                acumulado,
                puntosDisponibles)) {

            return "Imposible aprobar";
        }

        double porcentaje =
                calcularPorcentajeNecesario(
                        acumulado,
                        puntosDisponibles
                );

        if (porcentaje < 60) {

            return "Situación favorable";
        }

        if (porcentaje < 80) {

            return "Precaución";
        }

        return "Riesgo alto";
    }

    // Contabilizar actividades no entregadas

    public long contarNoEntregadas(
            List<Actividad> actividades) {

        return actividades.stream()

                .filter(Actividad::isNoEntregada)

                .count();
    }

    // Contabilizar entregas tardías

    public long contarEntregasTardias(
            List<Actividad> actividades) {

        return actividades.stream()

                .filter(Actividad::isEntregaTardia)

                .count();
    }

    // Contabilizar actividades vencidas

    public long contarVencidas(
            List<Actividad> actividades) {

        return actividades.stream()

                .filter(Actividad::isVencida)

                .count();
    }

    // Contabilizar actividades calificadas

    public long contarCalificadas(
            List<Actividad> actividades) {

        return actividades.stream()

                .filter(a ->
                        a.getEstado()
                                == Actividad.Estado.CALIFICADA
                )

                .count();
    }

    // Calcular porcentaje de puntualidad

    public double calcularPuntualidad(
            List<Actividad> actividades) {

        long entregadas = actividades.stream()

                .filter(a ->
                        a.getEstado()
                                == Actividad.Estado.ENTREGADA

                                || a.getEstado()
                                == Actividad.Estado.ENTREGA_TARDIA

                                || a.getEstado()
                                == Actividad.Estado.CALIFICADA
                )

                .count();

        if (entregadas == 0) {

            return 0.0;
        }

        long tardias =
                contarEntregasTardias(actividades);

        long puntuales =
                Math.max(0, entregadas - tardias);

        return (double) puntuales
                / entregadas * 100;
    }

    // Calcular porcentaje de cumplimiento

    public double calcularCumplimiento(
            List<Actividad> actividades) {

        long entregadas = actividades.stream()

                .filter(a ->
                        a.getEstado()
                                == Actividad.Estado.ENTREGADA

                                || a.getEstado()
                                == Actividad.Estado.ENTREGA_TARDIA

                                || a.getEstado()
                                == Actividad.Estado.CALIFICADA
                )

                .count();

        long noEntregadas =
                contarNoEntregadas(actividades);

        long resueltas =
                entregadas + noEntregadas;

        if (resueltas == 0) {

            return 0.0;
        }

        return (double) entregadas
                / resueltas * 100;
    }

    // Calcular el rendimiento individual de una actividad

    public Double calcularRendimientoActividad(
            Actividad actividad) {

        if (actividad.getPuntosMaximos() == null
                || actividad.getPuntosMaximos() <= 0) {

            return null;
        }

        if (actividad.isNoEntregada()) {

            return 0.0;
        }

        if (!actividad.isEvaluada()) {

            return null;
        }

        return calcularRendimiento(
                actividad.getPuntosObtenidos(),
                actividad.getPuntosMaximos()
        );
    }

    // Validar las calificaciones

    private void validarNota(double nota) {

        if (!Double.isFinite(nota)
                || nota < 0
                || nota > MAXIMO_POR_CORTE + TOLERANCIA) {

            throw new IllegalArgumentException(
                    "Las notas deben estar entre 0 y 100."
            );
        }
    }

    // Validar los puntos académicos

    private void validarPuntos(double puntos) {

        if (!Double.isFinite(puntos)
                || puntos < 0) {

            throw new IllegalArgumentException(
                    "La cantidad de puntos no es válida."
            );
        }
    }

    public double getMetaAprobacion() {

        return META_APROBACION;
    }

    public double getMaximoPorCorte() {

        return MAXIMO_POR_CORTE;
    }

    public double getMaximoAsignatura() {

        return MAXIMO_ASIGNATURA;
    }
}