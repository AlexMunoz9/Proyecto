package com.example.demo.service;

public class CalculadoraNotas {

    private static final double META_APROBACION = 210.0;
    private static final double MAXIMO_POR_CORTE = 100.0;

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

    // Calcular los puntos necesarios para aprobar

    public double calcularPuntosNecesarios(double acumulado) {

        validarPuntos(acumulado);

        return Math.max(0, META_APROBACION - acumulado);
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

    // Calcular el rendimiento de las actividades calificadas

    public double calcularRendimiento(
            double puntosObtenidos,
            double puntosEvaluados) {

        validarPuntos(puntosObtenidos);
        validarPuntos(puntosEvaluados);

        if (puntosObtenidos > puntosEvaluados + 0.000001) {

            throw new IllegalArgumentException(
                    "Los puntos obtenidos superan los evaluados."
            );
        }

        if (puntosEvaluados == 0) {
            return 0.0;
        }

        return puntosObtenidos / puntosEvaluados * 100;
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

    // Verificar si todavía es posible aprobar

    public boolean puedeAprobar(
            double acumulado,
            double puntosDisponibles) {

        validarPuntos(puntosDisponibles);

        return calcularPuntosNecesarios(acumulado)
                <= puntosDisponibles + 0.000001;
    }

    // Verificar según la cantidad de cortes pendientes

    public boolean puedeAprobar(
            double acumulado,
            int cortesPendientes) {

        if (cortesPendientes < 0 || cortesPendientes > 3) {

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

        return acumulado >= META_APROBACION;
    }

    // Calcular el porcentaje de progreso

    public double calcularProgreso(double acumulado) {

        validarPuntos(acumulado);

        return Math.min(
                100.0,
                acumulado / META_APROBACION * 100
        );
    }

    // Calcular el porcentaje de puntos que necesita obtener

    public double calcularPorcentajeNecesario(
            double acumulado,
            double puntosDisponibles) {

        validarPuntos(puntosDisponibles);

        double necesarios =
                calcularPuntosNecesarios(acumulado);

        if (necesarios == 0) {
            return 0.0;
        }

        if (puntosDisponibles == 0) {
            return Double.POSITIVE_INFINITY;
        }

        return necesarios / puntosDisponibles * 100;
    }

    // Validar las calificaciones

    private void validarNota(double nota) {

        if (!Double.isFinite(nota)
                || nota < 0
                || nota > MAXIMO_POR_CORTE + 0.000001) {

            throw new IllegalArgumentException(
                    "Las notas deben estar entre 0 y 100."
            );
        }
    }

    // Validar los puntos académicos

    private void validarPuntos(double puntos) {

        if (!Double.isFinite(puntos) || puntos < 0) {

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
}