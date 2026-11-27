
package com.example.demo.model;

public class AlertaAcademica {

    private String estado;
    private int puntosNecesarios;
    private int cortesPendientes;
    private String descripcion;

    public AlertaAcademica(String estado, int puntosNecesarios,
                           int cortesPendientes, String descripcion) {
        this.estado = estado;
        this.puntosNecesarios = puntosNecesarios;
        this.cortesPendientes = cortesPendientes;
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getPuntosNecesarios() {
        return puntosNecesarios;
    }

    public void setPuntosNecesarios(int puntosNecesarios) {
        this.puntosNecesarios = puntosNecesarios;
    }

    public int getCortesPendientes() {
        return cortesPendientes;
    }

    public void setCortesPendientes(int cortesPendientes) {
        this.cortesPendientes = cortesPendientes;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
