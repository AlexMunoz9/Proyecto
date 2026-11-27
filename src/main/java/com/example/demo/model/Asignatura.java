package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;

public class Asignatura {

    private Long id;
    private String nombre;
    private String codigo;
    private List<Corte> cortes;

    public Asignatura() {
        this.cortes = new ArrayList<>();
    }

    public Asignatura(Long id, String nombre, String codigo) {
        this.id = id;
        this.nombre = nombre;
        this.codigo = codigo;
        this.cortes = new ArrayList<>();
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

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public List<Corte> getCortes() {
        return cortes;
    }

    public void setCortes(List<Corte> cortes) {
        this.cortes = cortes;
    }
}