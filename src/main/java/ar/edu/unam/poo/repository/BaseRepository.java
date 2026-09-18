package ar.edu.unam.poo.repository;

import ar.edu.unam.poo.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Repositorio base genérico para coordinar transacciones y operaciones CRUD
 * básicas con JPA.
 */
public class BaseRepository {

    protected <R> R executeInTransaction(Function<EntityManager, R> action) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R result = action.apply(em);
            tx.commit();
            return result;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error en transacción JPA: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    protected void executeInTransactionVoid(Consumer<EntityManager> action) {
        executeInTransaction(em -> {
            action.accept(em);
            return null;
        });
    }

    public <T> T save(T entity) {
        return executeInTransaction(em -> {
            em.persist(entity);
            return entity;
        });
    }

    public <T> T update(T entity) {
        return executeInTransaction(em -> em.merge(entity));
    }

    public <T> void delete(Class<T> clazz, Object id) {
        executeInTransactionVoid(em -> {
            T found = em.find(clazz, id);
            if (found != null) {
                em.remove(found);
            }
        });
    }

    public <T> Optional<T> findById(Class<T> clazz, Object id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            T entity = em.find(clazz, id);
            return Optional.ofNullable(entity);
        } finally {
            em.close();
        }
    }

    public <T> List<T> findAll(Class<T> clazz) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM " + clazz.getSimpleName() + " e", clazz)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
