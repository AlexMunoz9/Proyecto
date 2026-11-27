package com.example.demo.model;

public class AlertaAcademica {

    private String estado;
    private double puntosNecesarios;
    private int cortesPendientes;
    private double puntosDisponibles;
    private String descripcion;

    public AlertaAcademica(
            String estado,
            double puntosNecesarios,
            int cortesPendientes,
            String descripcion) {

        this(
                estado,
                puntosNecesarios,
                cortesPendientes,
                cortesPendientes * 100.0,
                descripcion
        );
    }

    public AlertaAcademica(
            String estado,
            double puntosNecesarios,
            int cortesPendientes,
            double puntosDisponibles,
            String descripcion) {

        this.estado = estado;
        this.puntosNecesarios = puntosNecesarios;
        this.cortesPendientes = cortesPendientes;
        this.puntosDisponibles = puntosDisponibles;
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getPuntosNecesarios() {
        return puntosNecesarios;
    }

    public void setPuntosNecesarios(double puntosNecesarios) {
        this.puntosNecesarios = puntosNecesarios;
    }

    public int getCortesPendientes() {
        return cortesPendientes;
    }

    public void setCortesPendientes(int cortesPendientes) {
        this.cortesPendientes = cortesPendientes;
    }

    public double getPuntosDisponibles() {
        return puntosDisponibles;
    }

    public void setPuntosDisponibles(double puntosDisponibles) {
        this.puntosDisponibles = puntosDisponibles;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    // Identificar alertas académicas

    public boolean esAlerta() {

        return "Precaución".equals(estado)
                || "Riesgo alto".equals(estado)
                || "Imposible aprobar".equals(estado);
    }

    public boolean esRiesgoAlto() {

        return "Riesgo alto".equals(estado)
                || "Imposible aprobar".equals(estado);
    }

    public boolean metaAlcanzada() {

        return "Meta alcanzada".equals(estado);
    }
}