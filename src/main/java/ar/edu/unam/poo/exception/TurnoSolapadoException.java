package ar.edu.unam.poo.exception;

/**
 * Excepción lanzada cuando un veterinario o una mascota ya tienen un turno
 * asignado
 * en un intervalo de tiempo que se solapa con el nuevo turno.
 */
public class TurnoSolapadoException extends ReglaNegocioException {
    public TurnoSolapadoException(String message) {
        super(message);
    }
}
