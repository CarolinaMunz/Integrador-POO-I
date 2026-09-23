package ar.edu.unam.poo.util;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Gestor Singleton de EntityManagerFactory para la unidad de persistencia JPA.
 */
public class JpaUtil {

    private static final String PERSISTENCE_UNIT_NAME = "veterinariaPU";
    private static final Logger LOGGER = Logger.getLogger(JpaUtil.class.getName());
    private static EntityManagerFactory emf;

    private JpaUtil() {
        // Constructor privado para clase utilitaria
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            try {
                emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
            } catch (Exception e) {
                System.err.println("Error al inicializar EntityManagerFactory: " + e.getMessage());
                LOGGER.log(Level.SEVERE, "Error al inicializar EntityManagerFactory", e);
                throw new ExceptionInInitializerError(e);
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
