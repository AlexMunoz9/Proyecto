package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "detalle_evaluacion")
public class DetalleEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Evaluacion evaluacion;

    @ManyToOne(optional = false)
    private Criterio criterio;

    private double calificacion;

    private double pesoAplicado;

    public DetalleEvaluacion() {}

    public DetalleEvaluacion(
            Evaluacion evaluacion,
            Criterio criterio,
            double calificacion,
            double pesoAplicado) {

        this.evaluacion = evaluacion;
        this.criterio = criterio;
        this.calificacion = calificacion;
        this.pesoAplicado = pesoAplicado;
    }

    public Long getId() {
        return id;
    }

    public Evaluacion getEvaluacion() {
        return evaluacion;
    }

    public Criterio getCriterio() {
        return criterio;
    }

    public double getCalificacion() {
        return calificacion;
    }

    public double getPesoAplicado() {
        return pesoAplicado;
    }
}
