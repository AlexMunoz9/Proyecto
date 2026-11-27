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
        ENTREGA_TARDIA,
        NO_ENTREGADA,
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

    @Column(name = "entrega_tardia")
    private Boolean entregaTardia = false;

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
        this.entregaTardia = false;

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

    public boolean isEntregaTardia() {
        return Boolean.TRUE.equals(entregaTardia)
                || estado == Estado.ENTREGA_TARDIA;
    }

    public boolean isEvaluada() {
        return estado == Estado.NO_ENTREGADA
                || puntosObtenidos != null;
    }

    public boolean isNoEntregada() {
        return estado == Estado.NO_ENTREGADA;
    }

    public boolean isVencida() {

        return estado == Estado.PENDIENTE
                && fechaEntrega != null
                && fechaEntrega.isBefore(LocalDate.now());
    }

    public double getPuntosPerdidos() {

        if (!isEvaluada() || puntosMaximos == null) {
            return 0.0;
        }

        double obtenidos = puntosObtenidos == null
                ? 0.0
                : puntosObtenidos;

        return Math.max(0.0, puntosMaximos - obtenidos);
    }

    public double getPuntosDisponibles() {

        if (isEvaluada() || puntosMaximos == null) {
            return 0.0;
        }

        return puntosMaximos;
    }

    public String getEstadoVisible() {

        return switch (estado) {

            case PENDIENTE -> "Pendiente";

            case ENTREGADA -> "Entregada";

            case ENTREGA_TARDIA -> "Entrega tardía";

            case NO_ENTREGADA -> "No entregada";

            case CALIFICADA -> isEntregaTardia()
                    ? "Calificada (entrega tardía)"
                    : "Calificada";
        };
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

    // Actualización del estado de la actividad

    public void setEstado(Estado estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio."
            );
        }

        switch (estado) {

            case PENDIENTE -> {

                this.puntosObtenidos = null;
                this.entregaTardia = false;
            }

            case ENTREGADA -> {

                this.puntosObtenidos = null;
                this.entregaTardia = false;
            }

            case ENTREGA_TARDIA -> {

                this.puntosObtenidos = null;
                this.entregaTardia = true;
            }

            case NO_ENTREGADA -> {

                if (puntosMaximos == null) {
                    throw new IllegalArgumentException(
                            "Primero debes establecer los puntos máximos."
                    );
                }

                this.puntosObtenidos = 0.0;
                this.entregaTardia = false;
            }

            case CALIFICADA -> {

                if (puntosObtenidos == null
                        || this.estado == Estado.NO_ENTREGADA) {

                    throw new IllegalArgumentException(
                            "Debes registrar una calificación."
                    );
                }
            }
        }

        this.estado = estado;
    }

    // Validación de los puntos máximos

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

    // Registro de calificaciones

    public void setPuntosObtenidos(Double puntosObtenidos) {

        if (estado == Estado.NO_ENTREGADA) {

            if (puntosObtenidos == null
                    || puntosObtenidos != 0.0) {

                throw new IllegalArgumentException(
                        "Cambia el estado de la actividad antes de calificarla."
                );
            }

            this.puntosObtenidos = 0.0;
            return;
        }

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

            if (estado == Estado.ENTREGA_TARDIA) {
                this.entregaTardia = true;
            }

            this.estado = Estado.CALIFICADA;

        } else if (estado == Estado.CALIFICADA) {

            this.estado = isEntregaTardia()
                    ? Estado.ENTREGA_TARDIA
                    : Estado.ENTREGADA;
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