package ar.edu.unam.poo.repository;

import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class MascotaRepository extends BaseRepository {

    public Optional<Mascota> findById(Long nroFicha) {
        return findById(Mascota.class, nroFicha);
    }

    public List<Mascota> findAll() {
        return findAll(Mascota.class);
    }

    public List<Mascota> findActivas() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Mascota m JOIN FETCH m.cliente WHERE m.activo = true ORDER BY m.nombre", Mascota.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Mascota> findByCliente(Long clienteId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Mascota m JOIN FETCH m.cliente WHERE m.cliente.id = :clienteId AND m.activo = true ORDER BY m.nombre",
                    Mascota.class)
                    .setParameter("clienteId", clienteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Mascota> buscarPorTermino(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return findActivas();
        }
        String pattern = "%" + termino.trim().toLowerCase() + "%";
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Mascota m JOIN FETCH m.cliente WHERE m.activo = true AND (LOWER(m.nombre) LIKE :p OR LOWER(m.raza) LIKE :p) ORDER BY m.nombre",
                    Mascota.class)
                    .setParameter("p", pattern)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
