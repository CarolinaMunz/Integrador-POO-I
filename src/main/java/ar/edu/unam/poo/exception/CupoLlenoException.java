package ar.edu.unam.poo.exception;

/**
 * Excepción lanzada cuando el servicio de Guardería no dispone de cupos diarios
 * libres.
 */
public class CupoLlenoException extends ReglaNegocioException {
    public CupoLlenoException(String message) {
        super(message);
    }
}
