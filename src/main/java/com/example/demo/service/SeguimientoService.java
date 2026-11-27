
package com.example.demo.service;

import com.example.demo.model.AlertaAcademica;

public class SeguimientoService {

    private final CalculadoraNotas calculadora;

    public SeguimientoService() {
        this.calculadora = new CalculadoraNotas();
    }

    public int obtenerPuntosAcumulados(
            Integer primerCorte,
            Integer segundoCorte,
            Integer tercerCorte) {

        return calculadora.calcularPuntosAcumulados(
                primerCorte,
                segundoCorte,
                tercerCorte
        );
    }

    public int obtenerPuntosNecesarios(int acumulado) {
        return calculadora.calcularPuntosNecesarios(acumulado);
    }

    public double obtenerPromedio(
            Integer primerCorte,
            Integer segundoCorte,
            Integer tercerCorte) {

        return calculadora.calcularPromedio(
                primerCorte,
                segundoCorte,
                tercerCorte
        );
    }

    public AlertaAcademica generarAlerta(
            Integer primerCorte,
            Integer segundoCorte,
            Integer tercerCorte) {

        int acumulado = obtenerPuntosAcumulados(
                primerCorte,
                segundoCorte,
                tercerCorte
        );

        int puntosNecesarios = obtenerPuntosNecesarios(acumulado);

        int cortesPendientes = 0;

        if (primerCorte == null) cortesPendientes++;
        if (segundoCorte == null) cortesPendientes++;
        if (tercerCorte == null) cortesPendientes++;

        int puntosDisponibles = cortesPendientes * 100;

        String estado;
        String descripcion;

        if (puntosNecesarios == 0) {

            estado = "Meta alcanzada";
            descripcion = "El estudiante ya alcanzó los puntos necesarios.";

        } else if (puntosNecesarios > puntosDisponibles) {

            estado = "Imposible aprobar";
            descripcion = "Los puntos disponibles no son suficientes para aprobar.";

        } else {

            double porcentajeNecesario =
                    (double) puntosNecesarios / puntosDisponibles * 100;

            if (porcentajeNecesario <= 59) {

                estado = "Situación favorable";
                descripcion = "El estudiante necesita pocos puntos para aprobar.";

            } else if (porcentajeNecesario <= 79) {

                estado = "Precaución";
                descripcion = "El estudiante debe mejorar su rendimiento académico.";

            } else {

                estado = "Riesgo alto";
                descripcion = "El estudiante necesita obtener una puntuación elevada.";
            }
        }

        return new AlertaAcademica(
                estado,
                puntosNecesarios,
                cortesPendientes,
                descripcion
        );
    }

    public boolean estaAprobada(int acumulado) {
        return calculadora.metaAlcanzada(acumulado);
    }

    public boolean estaEnRiesgo(
            Integer primerCorte,
            Integer segundoCorte,
            Integer tercerCorte) {

        AlertaAcademica alerta = generarAlerta(
                primerCorte,
                segundoCorte,
                tercerCorte
        );

        return alerta.getEstado().equals("Riesgo alto")
                || alerta.getEstado().equals("Imposible aprobar");
    }
}
