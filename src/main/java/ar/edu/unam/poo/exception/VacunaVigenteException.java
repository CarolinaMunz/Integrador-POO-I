package ar.edu.unam.poo.exception;

/**
 * Excepción lanzada al intentar registrar o aplicar una vacuna que aún se
 * encuentra vigente
 * en la mascota según el período de periodicidad de la misma.
 */
public class VacunaVigenteException extends ReglaNegocioException {
    public VacunaVigenteException(String message) {
        super(message);
    }
}
