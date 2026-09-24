package ar.edu.unam.poo.repository;

import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class HistorialMedicoRepository extends BaseRepository {

    public Optional<HistorialMedico> findById(Long id) {
        return findById(HistorialMedico.class, id);
    }

    public List<HistorialMedico> findAllConDetalles() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT h FROM HistorialMedico h " +
                            "JOIN FETCH h.mascota m " +
                            "LEFT JOIN FETCH m.cliente " +
                            "JOIN FETCH h.turno t " +
                            "JOIN FETCH t.veterinario v " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio s " +
                            "ORDER BY h.fechaAtencion DESC",
                    HistorialMedico.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<HistorialMedico> findByMascota(Long nroFicha) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT h FROM HistorialMedico h " +
                            "JOIN FETCH h.turno t " +
                            "JOIN FETCH t.veterinario v " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio s " +
                            "WHERE h.mascota.nroFicha = :nroFicha " +
                            "ORDER BY h.fechaAtencion DESC",
                    HistorialMedico.class)
                    .setParameter("nroFicha", nroFicha)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<HistorialMedico> findByFiltros(Long nroFicha, LocalDate desde, LocalDate hasta) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT DISTINCT h FROM HistorialMedico h " +
                            "JOIN FETCH h.turno t " +
                            "JOIN FETCH t.veterinario v " +
                            "LEFT JOIN FETCH t.detalles d " +
                            "LEFT JOIN FETCH d.servicio s " +
                            "WHERE h.mascota.nroFicha = :nroFicha ");

            if (desde != null) {
                jpql.append("AND h.fechaAtencion >= :desde ");
            }
            if (hasta != null) {
                jpql.append("AND h.fechaAtencion <= :hasta ");
            }
            jpql.append("ORDER BY h.fechaAtencion DESC");

            var query = em.createQuery(jpql.toString(), HistorialMedico.class)
                    .setParameter("nroFicha", nroFicha);

            if (desde != null) {
                query.setParameter("desde", desde.atStartOfDay());
            }
            if (hasta != null) {
                query.setParameter("hasta", hasta.atTime(23, 59, 59));
            }

            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
