package ar.edu.unam.poo.repository;

import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class ServicioRepository extends BaseRepository {

    public Optional<Servicio> findById(Long id) {
        return findById(Servicio.class, id);
    }

    public List<Servicio> findAll() {
        return findAll(Servicio.class);
    }

    public Optional<TipoVacuna> findTipoVacunaById(Long id) {
        return findById(TipoVacuna.class, id);
    }

    public List<TipoVacuna> findAllTiposVacuna() {
        return findAll(TipoVacuna.class);
    }

    public Optional<TipoVacuna> findTipoVacunaByNombre(String nombre) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<TipoVacuna> list = em.createQuery(
                    "SELECT tv FROM TipoVacuna tv WHERE LOWER(tv.nombreComercial) = LOWER(:nombre)", TipoVacuna.class)
                    .setParameter("nombre", nombre.trim())
                    .getResultList();
            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }
}
