package com.example.demo.dao;

import com.example.demo.model.Actividad;
import com.example.demo.model.Corte;
import com.example.demo.util.JpaUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;

public class CorteDao {

    // Resumen académico del corte

    public record ResumenCorte(
            double puntosMaximos,
            double puntosRegistrados,
            double puntosAcumulados,
            double puntosPerdidos,
            double puntosPendientes,
            double puntosSinRegistrar,
            double puntosDisponibles,
            int actividadesPendientes,
            int actividadesNoEntregadas,
            int entregasTardias,
            boolean cerrado
    ) {
    }

    // Listar cortes de la carrera actual

    public List<Corte> listar(
            Long asignaturaId,
            Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                            "SELECT c FROM Corte c " +
                                    "WHERE c.asignatura.id = :asignaturaId " +
                                    "AND c.asignatura.usuario.id = :usuarioId " +
                                    "AND c.asignatura.carrera = " +
                                    "c.asignatura.usuario.carrera " +
                                    "AND c.asignatura.activa = true " +
                                    "ORDER BY c.numero",
                            Corte.class
                    )
                    .setParameter("asignaturaId", asignaturaId)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();

        } finally {

            em.close();
        }
    }

    // Buscar un corte de la carrera actual

    private Corte buscarCorte(
            EntityManager em,
            Long corteId,
            Long usuarioId) {

        return em.createQuery(
                        "SELECT c FROM Corte c " +
                                "WHERE c.id = :corteId " +
                                "AND c.asignatura.usuario.id = :usuarioId " +
                                "AND c.asignatura.carrera = " +
                                "c.asignatura.usuario.carrera " +
                                "AND c.asignatura.activa = true",
                        Corte.class
                )
                .setParameter("corteId", corteId)
                .setParameter("usuarioId", usuarioId)
                .getResultStream()
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El corte no existe o no pertenece " +
                                        "a tu carrera actual."
                        )
                );
    }

    // Obtener actividades del corte

    private List<Actividad> obtenerActividades(
            EntityManager em,
            Long corteId,
            Long usuarioId) {

        return em.createQuery(
                        "SELECT a FROM Actividad a " +
                                "WHERE a.corte.id = :corteId " +
                                "AND a.corte.asignatura.usuario.id = :usuarioId " +
                                "AND a.corte.asignatura.carrera = " +
                                "a.corte.asignatura.usuario.carrera " +
                                "AND a.corte.asignatura.activa = true",
                        Actividad.class
                )
                .setParameter("corteId", corteId)
                .setParameter("usuarioId", usuarioId)
                .getResultList();
    }

    // Calcular puntos acumulados

    public double calcularPuntos(
            Long corteId,
            Long usuarioId) {

        return obtenerResumen(
                corteId,
                usuarioId
        ).puntosAcumulados();
    }

    // Calcular puntos perdidos

    public double calcularPuntosPerdidos(
            Long corteId,
            Long usuarioId) {

        return obtenerResumen(
                corteId,
                usuarioId
        ).puntosPerdidos();
    }

    // Calcular puntos disponibles

    public double calcularPuntosDisponibles(
            Long corteId,
            Long usuarioId) {

        return obtenerResumen(
                corteId,
                usuarioId
        ).puntosDisponibles();
    }

    // Calcular puntos registrados

    public double calcularPuntosRegistrados(
            Long corteId,
            Long usuarioId) {

        return obtenerResumen(
                corteId,
                usuarioId
        ).puntosRegistrados();
    }

    // Obtener resumen completo del corte

    public ResumenCorte obtenerResumen(
            Long corteId,
            Long usuarioId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            Corte corte = buscarCorte(
                    em,
                    corteId,
                    usuarioId
            );

            List<Actividad> actividades =
                    obtenerActividades(
                            em,
                            corteId,
                            usuarioId
                    );

            double puntosMaximos =
                    corte.getPuntosMaximos();

            double registrados = 0;
            double acumulados = 0;
            double perdidos = 0;
            double pendientes = 0;

            int actividadesPendientes = 0;
            int actividadesNoEntregadas = 0;
            int entregasTardias = 0;

            for (Actividad actividad : actividades) {

                Double valor = actividad.getPuntosMaximos();

                Double nota = actividad.getPuntosObtenidos();

                if (actividad.isEntregaTardia()) {

                    entregasTardias++;
                }

                if (actividad.isNoEntregada()) {

                    actividadesNoEntregadas++;

                } else if (
                        actividad.getEstado()
                                != Actividad.Estado.CALIFICADA) {

                    actividadesPendientes++;
                }

                if (valor == null) {

                    continue;
                }

                registrados += valor;

                if (actividad.isNoEntregada()) {

                    perdidos += valor;

                    continue;
                }

                if (actividad.getEstado()
                        == Actividad.Estado.CALIFICADA
                        && nota != null) {

                    acumulados += nota;

                    perdidos += Math.max(
                            0,
                            valor - nota
                    );

                } else {

                    pendientes += valor;
                }
            }

            double sinRegistrar = Math.max(
                    0,
                    puntosMaximos - registrados
            );

            double disponibles;

            if (corte.isCerrado()) {

                disponibles = 0;

                perdidos = Math.max(
                        0,
                        puntosMaximos - acumulados
                );

                pendientes = 0;

            } else {

                disponibles = pendientes + sinRegistrar;

                disponibles = Math.min(
                        disponibles,
                        Math.max(
                                0,
                                puntosMaximos
                                        - acumulados
                                        - perdidos
                        )
                );
            }

            return new ResumenCorte(
                    puntosMaximos,
                    registrados,
                    acumulados,
                    perdidos,
                    pendientes,
                    sinRegistrar,
                    disponibles,
                    actividadesPendientes,
                    actividadesNoEntregadas,
                    entregasTardias,
                    corte.isCerrado()
            );

        } finally {

            em.close();
        }
    }

    // Cambiar estado del corte

    public void cambiarEstado(
            Long corteId,
            Long usuarioId,
            boolean cerrado) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Corte corte = buscarCorte(
                    em,
                    corteId,
                    usuarioId
            );

            // Evitar modificaciones simultáneas del corte

            em.refresh(
                    corte,
                    LockModeType.PESSIMISTIC_WRITE
            );

            // Verificar nuevamente la carrera actual

            buscarCorte(
                    em,
                    corteId,
                    usuarioId
            );

            if (cerrado) {

                List<Actividad> actividades =
                        obtenerActividades(
                                em,
                                corteId,
                                usuarioId
                        );

                for (Actividad actividad : actividades) {

                    if (actividad.getPuntosMaximos() == null) {

                        throw new IllegalArgumentException(
                                "La actividad "
                                        + actividad.getNombre()
                                        + " todavía no tiene "
                                        + "un valor definido."
                        );
                    }

                    if (actividad.isNoEntregada()) {

                        continue;
                    }

                    if (actividad.getPuntosMaximos() == 0) {

                        continue;
                    }

                    if (actividad.getEstado()
                            != Actividad.Estado.CALIFICADA
                            || actividad.getPuntosObtenidos() == null) {

                        throw new IllegalArgumentException(
                                "No puedes cerrar el corte. "
                                        + "La actividad "
                                        + actividad.getNombre()
                                        + " todavía está pendiente "
                                        + "de calificación."
                        );
                    }
                }
            }

            corte.setCerrado(cerrado);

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
}