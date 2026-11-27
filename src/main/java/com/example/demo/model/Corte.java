package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "cortes",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"asignatura_id", "numero"}
        )
)
public class Corte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false)
    private double puntosMaximos = 100;

    @Column(nullable = false)
    private boolean cerrado = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_id", nullable = false)
    private Asignatura asignatura;

    public Corte() {
    }

    public Corte(int numero, Asignatura asignatura) {
        setNumero(numero);
        this.asignatura = asignatura;
        this.puntosMaximos = 100;
        this.cerrado = false;
    }

    public Long getId() {
        return id;
    }

    public int getNumero() {
        return numero;
    }

    public double getPuntosMaximos() {
        return puntosMaximos;
    }

    public boolean isCerrado() {
        return cerrado;
    }

    public Asignatura getAsignatura() {
        return asignatura;
    }

    public void setNumero(int numero) {
        if (numero < 1 || numero > 3) {
            throw new IllegalArgumentException(
                    "Solo se permiten tres cortes."
            );
        }

        this.numero = numero;
    }

    public void setCerrado(boolean cerrado) {
        this.cerrado = cerrado;
    }

    public void setAsignatura(Asignatura asignatura) {
        this.asignatura = asignatura;
    }

    @Override
    public String toString() {
        return "Corte " + numero;
    }
}