package com.example.demo.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "evaluaciones")
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private LocalDate fecha;

    private double resultado;

    public Evaluacion() {}

    public Evaluacion(String nombre, double resultado) {
        this.nombre = nombre;
        this.resultado = resultado;
        this.fecha = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getResultado() {
        return resultado;
    }
}
