package ar.edu.unam.poo.repository;

import java.util.List;
import java.util.Optional;

import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;

public class VeterinarioRepository extends BaseRepository {

    public Optional<Veterinario> findById(Long id) {
        return findById(Veterinario.class, id);
    }

    public Optional<Veterinario> findByMatricula(String matricula) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Veterinario> results = em.createQuery(
                    "SELECT v FROM Veterinario v WHERE v.matricula = :mat", Veterinario.class)
                    .setParameter("mat", matricula)
                    .getResultList();
            return results.stream().findFirst();
        } finally {
            em.close();
        }
    }

    public List<Veterinario> findAll() {
        return findAll(Veterinario.class);
    }

    public List<Veterinario> findActivos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT v FROM Veterinario v WHERE v.activo = true ORDER BY v.apellido, v.nombre",
                    Veterinario.class).getResultList();
        } finally {
            em.close();
        }
    }
}
