package ar.edu.unam.poo.model;

/**
 * Enumeración que representa las especies de animales atendidas en la
 * veterinaria.
 */
public enum EspecieAnimal {
    PERRO("Perro"),
    GATO("Gato"),
    CONEJO("Conejo"),
    AVE("Ave"),
    OTRO("Otro");

    private final String descripcion;

    EspecieAnimal(String descripcion) {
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
