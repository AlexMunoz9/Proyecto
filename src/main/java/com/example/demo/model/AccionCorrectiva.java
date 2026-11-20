package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "acciones_correctivas")
public class AccionCorrectiva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descripcion;

    private String responsable;

    private String estado;

    public AccionCorrectiva() {}

    public AccionCorrectiva(
            String descripcion,
            String responsable) {

        this.descripcion = descripcion;
        this.responsable = responsable;
        this.estado = "Pendiente";
    }

    public Long getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getResponsable() {
        return responsable;
    }

    public String getEstado() {
        return estado;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
