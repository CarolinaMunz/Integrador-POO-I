package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Servicio de Aplicación de Vacunas. Requiere un TipoVacuna específico,
 * número de dosis y valida la vigencia según la periodicidad.
 */
@Entity
@Table(name = "vacunaciones")
public class Vacunacion extends Servicio {

    private LocalDate fechaAplicacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_vacuna_id")
    private TipoVacuna tipoVacuna;

    @Column
    private Integer dosis;

    public Vacunacion() {
        super();
    }

    public Vacunacion(String nombre, BigDecimal precio, Integer duracion, TipoVacuna tipoVacuna, Integer dosis) {
        super(nombre, precio, duracion);
        this.tipoVacuna = tipoVacuna;
        this.dosis = dosis != null ? dosis : 1;
        this.fechaAplicacion = LocalDate.now();
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public void setFechaAplicacion(LocalDate fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    public TipoVacuna getTipoVacuna() {
        return tipoVacuna;
    }

    public void setTipoVacuna(TipoVacuna tipoVacuna) {
        this.tipoVacuna = tipoVacuna;
    }

    public Integer getDosis() {
        return dosis;
    }

    public void setDosis(Integer dosis) {
        this.dosis = dosis;
    }

    /**
     * Verifica si la vacuna aplicada continúa vigente a la fecha actual.
     */
    public boolean verificarVigencia() {
        if (tipoVacuna == null || fechaAplicacion == null) {
            return false;
        }
        return tipoVacuna.estaVigente(fechaAplicacion);
    }

    public LocalDate getFechaVencimiento() {
        if (tipoVacuna == null || fechaAplicacion == null) {
            return null;
        }
        return tipoVacuna.getFechaVencimiento(fechaAplicacion);
    }

    @Override
    public boolean generarHistorial() {
        return true;
    }
}
