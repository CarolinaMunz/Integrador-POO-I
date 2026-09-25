package ar.edu.unam.poo.repository;

import ar.edu.unam.poo.model.TipoEstado;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TurnoRepository extends BaseRepository {

    public Optional<Turno> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Turno> results = em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio " +
                            "LEFT JOIN FETCH t.mascota m " +
                            "LEFT JOIN FETCH m.cliente " +
                            "LEFT JOIN FETCH t.veterinario " +
                            "WHERE t.id = :id",
                    Turno.class)
                    .setParameter("id", id)
                    .getResultList();
            return results.stream().findFirst();
        } finally {
            em.close();
        }
    }

    public List<Turno> findAllConDetalles() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio " +
                            "LEFT JOIN FETCH t.mascota m " +
                            "LEFT JOIN FETCH m.cliente " +
                            "LEFT JOIN FETCH t.veterinario " +
                            "ORDER BY t.fechaHora DESC",
                    Turno.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Turno> findByRango(LocalDate desde, LocalDate hasta) {
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.atTime(23, 59, 59);

        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio " +
                            "LEFT JOIN FETCH t.mascota m " +
                            "LEFT JOIN FETCH m.cliente " +
                            "LEFT JOIN FETCH t.veterinario " +
                            "WHERE t.fechaHora BETWEEN :inicio AND :fin " +
                            "ORDER BY t.fechaHora ASC",
                    Turno.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Turno> findByFecha(LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.atTime(23, 59, 59);

        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio " +
                            "LEFT JOIN FETCH t.mascota m " +
                            "LEFT JOIN FETCH m.cliente " +
                            "LEFT JOIN FETCH t.veterinario " +
                            "WHERE t.fechaHora BETWEEN :inicio AND :fin " +
                            "ORDER BY t.fechaHora ASC",
                    Turno.class)
                    .setParameter("inicio", inicioDia)
                    .setParameter("fin", finDia)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Turno> findByMascota(Long nroFicha) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio " +
                            "WHERE t.mascota.nroFicha = :nroFicha " +
                            "ORDER BY t.fechaHora DESC",
                    Turno.class)
                    .setParameter("nroFicha", nroFicha)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Turno> findByVeterinario(Long veterinarioId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "WHERE t.veterinario.id = :vetId " +
                            "ORDER BY t.fechaHora ASC",
                    Turno.class)
                    .setParameter("vetId", veterinarioId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retorna los turnos activos en un día específico para un veterinario.
     */
    public List<Turno> findActivosPorVeterinarioYDia(Long veterinarioId, LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.atTime(23, 59, 59);

        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles " +
                            "WHERE t.veterinario.id = :vetId " +
                            "AND t.estado != :cancelado " +
                            "AND t.fechaHora BETWEEN :inicio AND :fin",
                    Turno.class)
                    .setParameter("vetId", veterinarioId)
                    .setParameter("cancelado", TipoEstado.CANCELADO)
                    .setParameter("inicio", inicioDia)
                    .setParameter("fin", finDia)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retorna los turnos activos en un día específico para una mascota.
     */
    public List<Turno> findActivosPorMascotaYDia(Long mascotaId, LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.atTime(23, 59, 59);

        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT t FROM Turno t " +
                            "LEFT JOIN FETCH t.detalles " +
                            "WHERE t.mascota.nroFicha = :mascotaId " +
                            "AND t.estado != :cancelado " +
                            "AND t.fechaHora BETWEEN :inicio AND :fin",
                    Turno.class)
                    .setParameter("mascotaId", mascotaId)
                    .setParameter("cancelado", TipoEstado.CANCELADO)
                    .setParameter("inicio", inicioDia)
                    .setParameter("fin", finDia)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
