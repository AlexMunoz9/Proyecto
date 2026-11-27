package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;

public class Corte {

    private Long id;
    private String nombre;
    private Integer numero;
    private Integer puntosObtenidos;
    private List<Actividad> actividades;

    public Corte() {
        this.actividades = new ArrayList<>();
    }

    public Corte(Long id, String nombre, Integer numero,
                 Integer puntosObtenidos) {
        this.id = id;
        this.nombre = nombre;
        this.numero = numero;
        this.puntosObtenidos = puntosObtenidos;
        this.actividades = new ArrayList<>();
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

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public Integer getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public void setPuntosObtenidos(Integer puntosObtenidos) {
        this.puntosObtenidos = puntosObtenidos;
    }

    public List<Actividad> getActividades() {
        return actividades;
    }

    public void setActividades(List<Actividad> actividades) {
        this.actividades = actividades;
    }
}