
package com.example.demo.service;

public class CalculadoraNotas {

    private static final int META_APROBACION = 210;
    private static final int MAXIMO_POR_CORTE = 100;

    public int calcularPuntosAcumulados(Integer... notas) {

        int acumulado = 0;

        for (Integer nota : notas) {
            if (nota != null) {
                acumulado += nota;
            }
        }

        return acumulado;
    }

    public int calcularPuntosNecesarios(int acumulado) {

        return Math.max(0, META_APROBACION - acumulado);
    }

    public double calcularPromedio(Integer... notas) {

        int suma = 0;
        int cantidad = 0;

        for (Integer nota : notas) {
            if (nota != null) {
                suma += nota;
                cantidad++;
            }
        }

        if (cantidad == 0) {
            return 0.0;
        }

        return (double) suma / cantidad;
    }

    public boolean puedeAprobar(int acumulado, int cortesPendientes) {

        int puntosNecesarios = calcularPuntosNecesarios(acumulado);
        int puntosDisponibles = cortesPendientes * MAXIMO_POR_CORTE;

        return puntosNecesarios <= puntosDisponibles;
    }

    public boolean metaAlcanzada(int acumulado) {
        return acumulado >= META_APROBACION;
    }

    public int getMetaAprobacion() {
        return META_APROBACION;
    }
}
