package ar.edu.unam.poo.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa a una mascota registrada en la veterinaria.
 */
@Entity
@Table(name = "mascotas")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long nroFicha;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(length = 80)
    private String raza;

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EspecieAnimal especie;

    @Column(nullable = false)
    private boolean activo = true;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("fechaHora DESC")
    private final List<Turno> turnos = new ArrayList<>();

    public Mascota() {
    }

    public Mascota(String nombre, String raza, LocalDate fechaNacimiento, EspecieAnimal especie, Cliente cliente) {
        this.nombre = nombre;
        this.raza = raza;
        this.fechaNacimiento = fechaNacimiento;
        this.especie = especie;
        this.cliente = cliente;
        this.activo = true;
    }

    public Long getNroFicha() {
        return nroFicha;
    }

    public void setNroFicha(Long nroFicha) {
        this.nroFicha = nroFicha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public EspecieAnimal getEspecie() {
        return especie;
    }

    public void setEspecie(EspecieAnimal especie) {
        this.especie = especie;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<Turno> getTurnos() {
        return Collections.unmodifiableList(turnos);
    }

    public void agregarTurno(Turno turno) {
        if (turno != null && !turnos.contains(turno)) {
            turnos.add(turno);
            turno.setMascota(this);
        }
    }

    /**
     * Calcula la edad de la mascota en años a partir de su fecha de nacimiento.
     */
    public int calcularEdad() {
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    /**
     * Retorna todos los turnos que fueron atendidos (historial clínico).
     */
    public List<Turno> getHistorial() {
        List<Turno> atendidos = new ArrayList<>();
        for (Turno t : turnos) {
            if (t.getEstado() == TipoEstado.ATENDIDO) {
                atendidos.add(t);
            }
        }
        return atendidos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Mascota mascota = (Mascota) o;
        return nroFicha != null && Objects.equals(nroFicha, mascota.nroFicha);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return nombre + " (Ficha #" + nroFicha + ", " + (especie != null ? especie.getDescripcion() : "") + ")";
    }
}
