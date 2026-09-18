package ar.edu.unam.poo.exception;

/**
 * Excepción base para violaciones de reglas de negocio en el dominio
 * veterinario.
 */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String message) {
        super(message);
    }

    public ReglaNegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}
