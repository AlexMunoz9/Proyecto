package com.example.demo.dao;

import com.example.demo.model.Usuario;
import com.example.demo.util.JpaUtil;
import com.example.demo.util.PasswordUtil;

import jakarta.persistence.EntityManager;
import java.util.List;

public class UsuarioDao {

    public boolean existeUsuario(String username) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            Long cantidad = em.createQuery(
                            "SELECT COUNT(u) FROM Usuario u " +
                                    "WHERE LOWER(u.username) = LOWER(:username)",
                            Long.class
                    ).setParameter("username", username.trim())
                    .getSingleResult();

            return cantidad > 0;

        } finally {
            em.close();
        }
    }

    public void registrar(String username, String password,
                          String nombre) {

        registrar(username, password, nombre, "");
    }

    public void registrar(String username, String password,
                          String nombre, String carrera) {

        if (username == null || username.trim().length() < 4) {
            throw new IllegalArgumentException(
                    "El usuario debe tener al menos 4 caracteres."
            );
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingresa tu nombre completo."
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Long cantidad = em.createQuery(
                            "SELECT COUNT(u) FROM Usuario u " +
                                    "WHERE LOWER(u.username) = LOWER(:username)",
                            Long.class
                    ).setParameter("username", username.trim())
                    .getSingleResult();

            if (cantidad > 0) {
                throw new IllegalArgumentException(
                        "Este nombre de usuario ya está ocupado."
                );
            }

            Usuario usuario = new Usuario(
                    username.trim(),
                    PasswordUtil.generarHash(password),
                    nombre.trim(),
                    "ESTUDIANTE"
            );

            usuario.setCarrera(
                    carrera == null ? "" : carrera.trim()
            );

            em.persist(usuario);

            em.getTransaction().commit();

        } catch (RuntimeException e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public Usuario login(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingresa tu usuario y contraseña."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {

            List<Usuario> usuarios = em.createQuery(
                            "SELECT u FROM Usuario u " +
                                    "WHERE LOWER(u.username) = LOWER(:username)",
                            Usuario.class
                    ).setParameter("username", username.trim())
                    .getResultList();

            if (usuarios.isEmpty()) {

                throw new IllegalArgumentException(
                        "El usuario ingresado no está registrado."
                );
            }

            Usuario usuario = usuarios.get(0);

            if (!PasswordUtil.verificar(
                    password,
                    usuario.getPasswordHash())) {

                throw new IllegalArgumentException(
                        "La contraseña ingresada es incorrecta."
                );
            }

            return usuario;

        } finally {
            em.close();
        }
    }

    public Usuario actualizarPerfil(Long id, String nombre,
                                    String carrera, String foto) {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Usuario usuario = em.find(Usuario.class, id);

            if (usuario == null) {

                throw new IllegalArgumentException(
                        "El usuario no existe."
                );
            }

            usuario.setNombre(nombre.trim());

            usuario.setCarrera(
                    carrera == null ? "" : carrera.trim()
            );

            usuario.setRutaFoto(foto);

            em.getTransaction().commit();

            return usuario;

        } catch (RuntimeException e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public boolean existenUsuarios() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            Long cantidad = em.createQuery(
                    "SELECT COUNT(u) FROM Usuario u",
                    Long.class
            ).getSingleResult();

            return cantidad > 0;

        } finally {
            em.close();
        }
    }
}
