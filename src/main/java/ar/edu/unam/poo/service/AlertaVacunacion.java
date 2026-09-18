package ar.edu.unam.poo.service;

import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.TipoVacuna;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * DTO para representar el estado de alerta de una vacuna para una mascota.
 */
public class AlertaVacunacion {

    private final Mascota mascota;
    private final TipoVacuna tipoVacuna;
    private final LocalDate fechaUltimaAplicacion;
    private final LocalDate fechaVencimiento;
    private final long diasRestantes;
    private final String estado;

    public AlertaVacunacion(Mascota mascota, TipoVacuna tipoVacuna, LocalDate fechaUltimaAplicacion,
            LocalDate fechaVencimiento) {
        this.mascota = mascota;
        this.tipoVacuna = tipoVacuna;
        this.fechaUltimaAplicacion = fechaUltimaAplicacion;
        this.fechaVencimiento = fechaVencimiento;

        if (fechaVencimiento == null) {
            this.diasRestantes = Long.MIN_VALUE;
            this.estado = "SIN REGISTRO";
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

    public LocalDate getFechaUltimaAplicacion() {
        return fechaUltimaAplicacion;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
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
}
