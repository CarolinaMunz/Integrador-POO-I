package ar.edu.unam.poo.model;

/**
 * Enumeración que representa las especialidades médicas y profesionales del
 * veterinario.
 */
public enum Especialidad {
    MEDICINA_INTERNA("Medicina Interna"),
    CIRUGIA("Cirugía"),
    MEDICINA_ANIMALES_DE_GRANJA("Medicina de Animales de Granja"),
    PELUQUERIA("Peluquería"),
    OTRA("Otra");

    private final String descripcion;

    Especialidad(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
