package com.example.demo.model;

import jakarta.persistence.*;
import com.example.demo.util.PlanEstudios;

@Entity
@Table(name = "asignaturas")
public class Asignatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 100)
    private String docente;

    @Column(length = 50)
    private String periodo;

    private Integer semestre;

    @Column(nullable = false, length = 150)
    private String carrera;

    @Column(nullable = false)
    private boolean activa = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Asignatura() {
    }

    public Asignatura(String nombre, String docente,
                      String periodo, Usuario usuario) {

        this.nombre = nombre;
        this.docente = docente;
        this.periodo = periodo;
        this.usuario = usuario;
        this.activa = true;

        if (usuario != null) {
            setCarrera(usuario.getCarrera());
        }
    }

    public Asignatura(String nombre, String docente,
                      String periodo, Integer semestre,
                      Usuario usuario) {

        this(nombre, docente, periodo, usuario);
        setSemestre(semestre);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocente() {
        return docente;
    }

    public String getPeriodo() {
        return periodo;
    }

    public Integer getSemestre() {
        return semestre;
    }

    public String getCarrera() {
        return carrera;
    }

    public boolean isActiva() {
        return activa;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDocente(String docente) {
        this.docente = docente;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public void setSemestre(Integer semestre) {

        if (semestre != null &&
                (semestre < 1 || semestre > 10)) {

            throw new IllegalArgumentException(
                    "El semestre debe estar entre 1 y 10."
            );
        }

        this.semestre = semestre;
    }

    // Carrera a la que pertenece la asignatura

    public void setCarrera(String carrera) {

        if (carrera == null || carrera.isBlank()) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una carrera."
            );
        }

        String carreraNormalizada =
                PlanEstudios.normalizarCarrera(carrera);

        if (carreraNormalizada == null ||
                !PlanEstudios.tienePensum(carreraNormalizada)) {

            throw new IllegalArgumentException(
                    "La carrera seleccionada no tiene un pensum disponible."
            );
        }

        this.carrera = carreraNormalizada;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return nombre;
    }
}