package ar.edu.unam.poo.service;

import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Veterinario;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * DTO para representar el registro individual de una vacuna aplicada en la clínica.
 */
public class AplicacionVacunaDTO {

    private final Mascota mascota;
    private final TipoVacuna tipoVacuna;
    private final String nombreServicio;
    private final LocalDate fechaAplicacion;
    private final LocalDate fechaVencimiento;
    private final Veterinario veterinario;
    private final String diagnostico;
    private final String tratamiento;
    private final String observaciones;
    private final long diasRestantes;
    private final String estado;

    public AplicacionVacunaDTO(Mascota mascota, TipoVacuna tipoVacuna, String nombreServicio,
                               LocalDate fechaAplicacion, LocalDate fechaVencimiento,
                               Veterinario veterinario, String diagnostico,
                               String tratamiento, String observaciones) {
        this.mascota = mascota;
        this.tipoVacuna = tipoVacuna;
        this.nombreServicio = nombreServicio;
        this.fechaAplicacion = fechaAplicacion;
        this.fechaVencimiento = fechaVencimiento;
        this.veterinario = veterinario;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observaciones = observaciones;

        if (fechaVencimiento == null) {
            this.diasRestantes = Long.MIN_VALUE;
            this.estado = "SIN VENCIMIENTO";
        } else {
            LocalDate hoy = LocalDate.now();
            this.diasRestantes = ChronoUnit.DAYS.between(hoy, fechaVencimiento);
            if (diasRestantes < 0) {
                this.estado = "VENCIDA (" + Math.abs(diasRestantes) + " días)";
            } else if (diasRestantes <= 30) {
                this.estado = "PRÓXIMA A VENCER (" + diasRestantes + " días)";
            } else {
                this.estado = "VIGENTE";
            }
        }
    }

    public Mascota getMascota() {
        return mascota;
    }

    public TipoVacuna getTipoVacuna() {
        return tipoVacuna;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public long getDiasRestantes() {
        return diasRestantes;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isVencida() {
        return diasRestantes < 0;
    }

    public boolean isProximaAVencer() {
        return diasRestantes >= 0 && diasRestantes <= 30;
    }

    public boolean isVigente() {
        return diasRestantes > 30;
    }
}
