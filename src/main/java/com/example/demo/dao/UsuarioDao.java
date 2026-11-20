package com.example.demo.dao;

import com.example.demo.util.JpaUtil;
import com.example.demo.util.PasswordUtil;
import com.example.demo.model.Usuario;
import jakarta.persistence.EntityManager;
import java.util.List;

public class UsuarioDao {

    public void registrar(
            String username,
            String password,
            String nombre) {

        if (username == null || username.isBlank()
                || password == null || password.length() < 8
                || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "Datos de usuario inválidos."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Usuario usuario = new Usuario(
                    username.trim(),
                    PasswordUtil.generarHash(password),
                    nombre.trim(),
                    "ADMIN"
            );

            em.persist(usuario);
            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }

    public Usuario login(String username, String password) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            List<Usuario> usuarios = em.createQuery(
                            "SELECT u FROM Usuario u " +
                                    "WHERE u.username = :username",
                            Usuario.class
                    ).setParameter("username", username)
                    .getResultList();

            if (usuarios.isEmpty()) {
                return null;
            }

            Usuario usuario = usuarios.get(0);

            return PasswordUtil.verificar(
                    password, usuario.getPasswordHash()
            ) ? usuario : null;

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
