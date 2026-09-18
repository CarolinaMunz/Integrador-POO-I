package ar.edu.unam.poo.exception;

/**
 * Excepción lanzada cuando se intenta cancelar un turno con menos de 24 horas
 * de anticipación
 * o cuando el turno se encuentra en un estado que no admite cancelación (ej.
 * ATENDIDO).
 */
public class CancelacionInvalidaException extends ReglaNegocioException {
    public CancelacionInvalidaException(String message) {
        super(message);
    }
}
