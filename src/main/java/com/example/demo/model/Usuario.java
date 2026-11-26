package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    // lo modifique para que lo buscara en mi base de datos, borralo si no lo necesitas o lo usas
    @Column(name = "\"passwordHash\"", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String nombre;

    private String rol;

    public Usuario() {}

    public Usuario(String username, String passwordHash,
                   String nombre, String rol) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }
}
