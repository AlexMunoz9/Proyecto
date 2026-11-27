package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "actividades")
public class Actividad {

    public enum Tipo {
        TAREA,
        EXAMEN,
        PROYECTO,
        PRESENTACION,
        LABORATORIO,
        OTRO
    }

    public enum Estado {
        PENDIENTE,
        ENTREGADA,
        CALIFICADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Tipo tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.PENDIENTE;

    private Double puntosMaximos;

    private Double puntosObtenidos;

    private LocalDate fechaEntrega;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "corte_id", nullable = false)
    private Corte corte;

    public Actividad() {
    }

    public Actividad(String nombre, Tipo tipo,
                     Double puntosMaximos, Corte corte) {

        this.nombre = nombre;
        this.tipo = tipo;
        this.corte = corte;
        this.estado = Estado.PENDIENTE;

        setPuntosMaximos(puntosMaximos);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Estado getEstado() {
        return estado;
    }

    public Double getPuntosMaximos() {
        return puntosMaximos;
    }

    public Double getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public Corte getCorte() {
        return corte;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }

    public void setEstado(Estado estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio."
            );
        }

        if (estado == Estado.CALIFICADA
                && puntosObtenidos == null) {
            throw new IllegalArgumentException(
                    "Debes registrar una calificación."
            );
        }

        if (estado != Estado.CALIFICADA) {
            this.puntosObtenidos = null;
        }

        this.estado = estado;
    }

    public void setPuntosMaximos(Double puntosMaximos) {

        if (puntosMaximos != null &&
                (!Double.isFinite(puntosMaximos)
                        || puntosMaximos < 0
                        || puntosMaximos > 100)) {

            throw new IllegalArgumentException(
                    "Los puntos máximos deben estar entre 0 y 100."
            );
        }

        if (puntosObtenidos != null &&
                (puntosMaximos == null
                        || puntosObtenidos > puntosMaximos)) {

            throw new IllegalArgumentException(
                    "Los puntos máximos no pueden ser inferiores a la nota."
            );
        }

        this.puntosMaximos = puntosMaximos;
    }

    public void setPuntosObtenidos(Double puntosObtenidos) {

        if (puntosObtenidos != null) {

            if (puntosMaximos == null) {
                throw new IllegalArgumentException(
                        "Primero debes establecer los puntos máximos."
                );
            }

            if (!Double.isFinite(puntosObtenidos)
                    || puntosObtenidos < 0
                    || puntosObtenidos > puntosMaximos) {

                throw new IllegalArgumentException(
                        "La calificación no es válida."
                );
            }

            this.estado = Estado.CALIFICADA;

        } else if (estado == Estado.CALIFICADA) {

            this.estado = Estado.ENTREGADA;
        }

        this.puntosObtenidos = puntosObtenidos;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public void setCorte(Corte corte) {
        this.corte = corte;
    }

    @Override
    public String toString() {
        return nombre;
    }
}