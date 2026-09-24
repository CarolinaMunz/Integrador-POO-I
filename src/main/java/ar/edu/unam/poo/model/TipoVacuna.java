package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa el tipo o catálogo de vacunas disponibles en la clínica,
 * su periodicidad de refuerzo y la enfermedad que previene.
 */
@Entity
@Table(name = "tipos_vacuna")
public class TipoVacuna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombreComercial;

    @Column(nullable = false, length = 120)
    private String tipoEnfermedad;

    @Column(nullable = false)
    private Integer periodicidadMeses;

    public TipoVacuna() {
    }

    public TipoVacuna(String nombreComercial, String tipoEnfermedad, Integer periodicidadMeses) {
        this.nombreComercial = nombreComercial;
        this.tipoEnfermedad = tipoEnfermedad;
        this.periodicidadMeses = periodicidadMeses;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public String getTipoEnfermedad() {
        return tipoEnfermedad;
    }

    public void setTipoEnfermedad(String tipoEnfermedad) {
        this.tipoEnfermedad = tipoEnfermedad;
    }

    public Integer getPeriodicidadMeses() {
        return periodicidadMeses;
    }

    public void setPeriodicidadMeses(Integer periodicidadMeses) {
        this.periodicidadMeses = periodicidadMeses;
    }

    /**
     * Calcula la fecha exacta en la cual vence una dosis aplicada en la fecha dada.
     */
    public LocalDate getFechaVencimiento(LocalDate fechaAplicacion) {
        if (fechaAplicacion == null || periodicidadMeses == null) {
            return null;
        }
        return fechaAplicacion.plusMonths(periodicidadMeses);
    }

    /**
     * Verifica si una vacuna aplicada en fechaUltimaAplicacion se encuentra vigente
     * al día de hoy (o una fecha de referencia).
     */
    public boolean estaVigente(LocalDate fechaUltimaAplicacion) {
        return estaVigente(fechaUltimaAplicacion, LocalDate.now());
    }

    public boolean estaVigente(LocalDate fechaUltimaAplicacion, LocalDate fechaReferencia) {
        if (fechaUltimaAplicacion == null) {
            return false;
        }
        LocalDate vencimiento = getFechaVencimiento(fechaUltimaAplicacion);
        // Si la fecha de referencia es anterior al vencimiento, sigue vigente
        return fechaReferencia.isBefore(vencimiento);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        TipoVacuna that = (TipoVacuna) o;
        if (id != null && that.id != null) {
            return Objects.equals(id, that.id);
        }
        return nombreComercial != null && Objects.equals(nombreComercial, that.nombreComercial);
    }

    @Override
    public int hashCode() {
        return nombreComercial != null ? Objects.hash(nombreComercial) : getClass().hashCode();
    }

    @Override
    public String toString() {
        return nombreComercial + " (" + tipoEnfermedad + ", cada " + periodicidadMeses + " meses)";
    }
}
