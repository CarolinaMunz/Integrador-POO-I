package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa el registro clínico/historial médico generado tras atender un
 * turno.
 */
@Entity
@Table(name = "historiales_medicos")
public class HistorialMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "turno_id", nullable = false, unique = true)
    private Turno turno;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;

    @Column(nullable = false)
    private LocalDateTime fechaAtencion;

    @Column(length = 1000)
    private String diagnostico;

    @Column(length = 1000)
    private String tratamiento;

    @Column(length = 1000)
    private String observaciones;

    public HistorialMedico() {
    }

    public HistorialMedico(Turno turno, String diagnostico, String tratamiento, String observaciones) {
        archivarTurno(turno);
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observaciones = observaciones;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    public LocalDateTime getFechaAtencion() {
        return fechaAtencion;
    }

    public void setFechaAtencion(LocalDateTime fechaAtencion) {
        this.fechaAtencion = fechaAtencion;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * Vincula y archiva el turno atendido en el historial médico.
     */
    public void archivarTurno(Turno turno) {
        if (turno == null) {
            throw new IllegalArgumentException("El turno a archivar no puede ser nulo.");
        }
        this.turno = turno;
        this.mascota = turno.getMascota();
        this.fechaAtencion = turno.getFechaHora();
        turno.setHistorialMedico(this);
    }

    /**
     * Retorna una representación en texto del registro médico.
     */
    public String getRegistro() {
        StringBuilder sb = new StringBuilder();
        sb.append("Fecha: ").append(fechaAtencion != null ? fechaAtencion.toString() : "N/D").append("\n");
        if (turno != null && turno.getVeterinario() != null) {
            sb.append("Veterinario: ").append(turno.getVeterinario().getNombreCompleto()).append("\n");
        }
        if (diagnostico != null && !diagnostico.isBlank()) {
            sb.append("Diagnóstico: ").append(diagnostico).append("\n");
        }
        if (tratamiento != null && !tratamiento.isBlank()) {
            sb.append("Tratamiento: ").append(tratamiento).append("\n");
        }
        if (observaciones != null && !observaciones.isBlank()) {
            sb.append("Observaciones: ").append(observaciones).append("\n");
        }
        return sb.toString();
    }

    /**
     * Comprueba si el registro pertenece a una mascota dada.
     */
    public boolean filtrarPorMascota(Mascota m) {
        return m != null && this.mascota != null && Objects.equals(this.mascota.getNroFicha(), m.getNroFicha());
    }

    /**
     * Comprueba si el registro corresponde a una fecha dada.
     */
    public boolean filtrarPorFecha(LocalDate f) {
        return f != null && this.fechaAtencion != null && this.fechaAtencion.toLocalDate().equals(f);
    }

    /**
     * Comprueba si el registro incluye una aplicación de un TipoVacuna específico.
     */
    public boolean filtrarPorTipoVacuna(TipoVacuna tipoVacuna) {
        if (tipoVacuna == null || turno == null)
            return false;
        for (DetalleServicio ds : turno.getDetalles()) {
            if (ds.getServicio() instanceof Vacunacion vac) {
                if (Objects.equals(vac.getTipoVacuna(), tipoVacuna)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Comprueba si el registro contiene un servicio específico.
     */
    public boolean filtrarPorServicio(Servicio servicio) {
        if (servicio == null || turno == null)
            return false;
        for (DetalleServicio ds : turno.getDetalles()) {
            if (Objects.equals(ds.getServicio().getId(), servicio.getId())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        HistorialMedico that = (HistorialMedico) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Historial #" + id + " - " + (mascota != null ? mascota.getNombre() : "") + " (" + fechaAtencion + ")";
    }
}
