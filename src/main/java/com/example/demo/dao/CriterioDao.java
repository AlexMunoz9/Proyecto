package com.example.demo.dao;

import com.example.demo.model.Criterio;
import com.example.demo.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CriterioDao {

    // Funcion encargada de insertar un nuevo criterio en la base de datos
    public void insertar(String nombre, double peso) {
        if (nombre == null || peso == 0.0){
            throw new IllegalArgumentException(
                    "Datos de usuario inválidos."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Criterio criterio = new Criterio(nombre, peso);

            em.persist(criterio);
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

    // Funcion encargada de obtener cada criterio en la base de datos
    public List<Criterio> listarTodos() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT c FROM Criterio c ORDER BY c.id ASC",
                    Criterio.class
            ).getResultList();
        }
    }

    // Funcion encargada de eliminar los criterios en la base de datos
    public void eliminar(Criterio criterio) {
        if (criterio == null || criterio.getId() == null) {
            throw new IllegalArgumentException("Criterio inválido para eliminar.");
        }

        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            em.createQuery("DELETE FROM Criterio c WHERE c.id = :id")
                    .setParameter("id", criterio.getId())
                    .executeUpdate();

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

    public void actualizar(Criterio criterio) {
        if (criterio == null || criterio.getId() == null) {
            throw new IllegalArgumentException("Criterio inválido para actualizar.");
        }

        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Criterio entidad = em.find(Criterio.class, criterio.getId());
            if (entidad == null) {
                throw new IllegalStateException("El criterio ya no existe en la base de datos.");
            }

            entidad.setNombre(criterio.getNombre());
            entidad.setPeso(criterio.getPeso());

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
}
