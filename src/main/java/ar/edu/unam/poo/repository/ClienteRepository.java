package ar.edu.unam.poo.repository;

import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class ClienteRepository extends BaseRepository {

    public Optional<Cliente> findByIdWithMascotas(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Cliente> results = em.createQuery(
                    "SELECT DISTINCT c FROM Cliente c LEFT JOIN FETCH c.mascotas WHERE c.id = :id", Cliente.class)
                    .setParameter("id", id)
                    .getResultList();
            return results.stream().findFirst();
        } finally {
            em.close();
        }
    }

    public Optional<Cliente> findByDni(String dni) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Cliente> results = em.createQuery(
                    "SELECT c FROM Cliente c WHERE c.dni = :dni", Cliente.class)
                    .setParameter("dni", dni)
                    .getResultList();
            return results.stream().findFirst();
        } finally {
            em.close();
        }
    }

    public List<Cliente> findAll() {
        return findAll(Cliente.class);
    }

    public List<Cliente> buscarPorTermino(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return findAll();
        }
        String pattern = "%" + termino.trim().toLowerCase() + "%";
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Cliente c WHERE LOWER(c.nombre) LIKE :p OR LOWER(c.apellido) LIKE :p OR c.dni LIKE :p ORDER BY c.apellido, c.nombre",
                    Cliente.class)
                    .setParameter("p", pattern)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
