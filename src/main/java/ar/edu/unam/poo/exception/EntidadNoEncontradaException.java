package ar.edu.unam.poo.exception;

/**
 * Excepción lanzada cuando no se encuentra una entidad requerida por su ID o
 * clave única.
 */
public class EntidadNoEncontradaException extends ReglaNegocioException {
    public EntidadNoEncontradaException(String message) {
        super(message);
    }
}
