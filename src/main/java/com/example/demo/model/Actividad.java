package com.example.demo.model;

public class Actividad {

    private Long id;
    private String nombre;
    private String descripcion;
    private Integer puntosMaximos;
    private Integer puntosObtenidos;
    private boolean calificada;

    public Actividad() {
    }

    public Actividad(Long id, String nombre, String descripcion,
                     Integer puntosMaximos, Integer puntosObtenidos,
                     boolean calificada) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.puntosMaximos = puntosMaximos;
        this.puntosObtenidos = puntosObtenidos;
        this.calificada = calificada;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getPuntosMaximos() {
        return puntosMaximos;
    }

    public void setPuntosMaximos(Integer puntosMaximos) {
        this.puntosMaximos = puntosMaximos;
    }

    public Integer getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public void setPuntosObtenidos(Integer puntosObtenidos) {
        this.puntosObtenidos = puntosObtenidos;
    }

    public boolean isCalificada() {
        return calificada;
    }

    public void setCalificada(boolean calificada) {
        this.calificada = calificada;
    }
}