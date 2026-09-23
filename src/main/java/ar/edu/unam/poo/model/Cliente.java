package ar.edu.unam.poo.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa a un cliente/dueño de mascotas en la veterinaria.
 */
@Entity
@Table(name = "clientes")
public class Cliente extends Persona {

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Mascota> mascotas = new ArrayList<>();

    public Cliente() {
        super();
    }

    public Cliente(String nombre, String apellido, String dni, String telefono, String email) {
        super(nombre, apellido, dni, telefono, email);
    }

    public List<Mascota> getMascotas() {
        return Collections.unmodifiableList(mascotas);
    }

    /**
     * Agrega una mascota garantizando la relación bidireccional cliente-mascota.
     */
    public void agregarMascota(Mascota mascota) {
        if (mascota == null) {
            throw new IllegalArgumentException("La mascota no puede ser nula.");
        }
        if (!mascotas.contains(mascota)) {
            mascotas.add(mascota);
            mascota.setCliente(this);
        }
    }

    public void removerMascota(Mascota mascota) {
        if (mascota != null && mascotas.contains(mascota)) {
            mascotas.remove(mascota);
            mascota.setCliente(null);
        }
    }

    public List<Mascota> getMascotasActivas() {
        List<Mascota> activas = new ArrayList<>();
        for (Mascota m : mascotas) {
            if (m.isActivo()) {
                activas.add(m);
            }
        }
        return activas;
    }
}
