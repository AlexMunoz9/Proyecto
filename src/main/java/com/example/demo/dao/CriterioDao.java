package com.example.demo.dao;

import com.example.demo.model.Criterio;
import com.example.demo.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

// Clase DAO encargada de las operaciones en base de datos para la entidad Criterio
public class CriterioDao {

    // Inserta un nuevo criterio en la base de datos
    public void insertar(String nombre, double peso) {
        // Valida que el nombre exista y el peso no sea cero
        if (nombre == null || peso == 0.0) {
            throw new IllegalArgumentException(
                    "Datos de usuario inválidos."
            );
        }

        // Abre una sesión de JPA para trabajar con la base de datos
        EntityManager em = JpaUtil.getEntityManager();

        try {
            // Inicia la transacción
            em.getTransaction().begin();

            // Crea la entidad y la marca para guardarla
            Criterio criterio = new Criterio(nombre, peso);
            em.persist(criterio);

            // Confirma y guarda los cambios en la base de datos
            em.getTransaction().commit();

        } catch (Exception e) {
            // Si hubo un error y la transacción sigue abierta, revierte los cambios
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            // Relanza el error como excepción en tiempo de ejecución
            throw new RuntimeException(e);
        } finally {
            // Cierra el EntityManager para liberar recursos
            em.close();
        }
    }

    // Obtiene todos los criterios ordenados por su id de forma ascendente
    public List<Criterio> listarTodos() {
        // Abre y cierra automáticamente el EntityManager al terminar
        try (EntityManager em = JpaUtil.getEntityManager()) {
            // Ejecuta la consulta JPQL y devuelve la lista de resultados
            return em.createQuery(
                    "SELECT c FROM Criterio c ORDER BY c.id ASC",
                    Criterio.class
            ).getResultList();
        }
    }

    // Elimina un criterio de la base de datos según su id
    public void eliminar(Criterio criterio) {
        // Verifica que el criterio y su id no sean nulos antes de borrar
        if (criterio == null || criterio.getId() == null) {
            throw new IllegalArgumentException("Criterio inválido para eliminar.");
        }

        // Abre la sesión de JPA
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Inicia la transacción
            em.getTransaction().begin();

            // Ejecuta el borrado en JPQL filtrando por el id recibido
            em.createQuery("DELETE FROM Criterio c WHERE c.id = :id")
                    .setParameter("id", criterio.getId())
                    .executeUpdate();

            // Confirma la eliminación en la base de datos
            em.getTransaction().commit();
        } catch (Exception e) {
            // Revierte la transacción si ocurrió algún error
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e);
        } finally {
            // Cierra el EntityManager
            em.close();
        }
    }

    // Actualiza el nombre y el peso de un criterio existente en la base de datos
    public void actualizar(Criterio criterio) {
        // Verifica que el criterio y su id no sean nulos antes de actualizar
        if (criterio == null || criterio.getId() == null) {
            throw new IllegalArgumentException("Criterio inválido para actualizar.");
        }

        // Abre la sesión de JPA
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Inicia la transacción
            em.getTransaction().begin();

            // Busca el registro actual en la base de datos por su id
            Criterio entidad = em.find(Criterio.class, criterio.getId());
            // Si no existe, lanza una excepción para evitar un error posterior
            if (entidad == null) {
                throw new IllegalStateException("El criterio ya no existe en la base de datos.");
            }

            // Actualiza los campos con los nuevos valores
            entidad.setNombre(criterio.getNombre());
            entidad.setPeso(criterio.getPeso());

            // Confirma los cambios en la base de datos
            em.getTransaction().commit();
        } catch (Exception e) {
            // Revierte la transacción si hubo algún problema
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e);
        } finally {
            // Cierra el EntityManager
            em.close();
        }
    }
}