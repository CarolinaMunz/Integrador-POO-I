package ar.edu.unam.poo.model;

/**
 * Estados del ciclo de vida de un Turno veterinario.
 */
public enum TipoEstado {
    PENDIENTE("Pendiente"),
    CONFIRMADO("Confirmado"),
    ATENDIDO("Atendido"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    TipoEstado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
