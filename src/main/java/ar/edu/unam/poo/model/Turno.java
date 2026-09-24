package ar.edu.unam.poo.model;

import ar.edu.unam.poo.exception.CancelacionInvalidaException;
import ar.edu.unam.poo.exception.ReglaNegocioException;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa un Turno programado para una mascota y un veterinario,
 * con uno o más servicios y gestión completa de su ciclo de vida.
 */
@Entity
@Table(name = "turnos")
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoEstado estado = TipoEstado.PENDIENTE;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "veterinario_id", nullable = false)
    private Veterinario veterinario;

    @OneToMany(mappedBy = "turno", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleServicio> detalles = new ArrayList<>();

    @OneToOne(mappedBy = "turno", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private HistorialMedico historialMedico;

    public Turno() {
    }

    public Turno(LocalDateTime fechaHora, Mascota mascota, Veterinario veterinario) {
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora del turno no pueden ser nulas.");
        }
        if (mascota == null) {
            throw new IllegalArgumentException("El turno debe estar asignado a una mascota obligatoriamente.");
        }
        if (veterinario == null) {
            throw new IllegalArgumentException("El turno debe estar asignado a un veterinario obligatoriamente.");
        }
        this.fechaHora = fechaHora;
        this.mascota = mascota;
        this.veterinario = veterinario;
        this.estado = TipoEstado.PENDIENTE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public TipoEstado getEstado() {
        return estado;
    }

    public void setEstado(TipoEstado estado) {
        this.estado = estado;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }

    public List<DetalleServicio> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public HistorialMedico getHistorialMedico() {
        return historialMedico;
    }

    public void setHistorialMedico(HistorialMedico historialMedico) {
        this.historialMedico = historialMedico;
    }

    /**
     * Agrega un servicio al turno, registrando automáticamente su precio y duración
     * congelados.
     */
    public void agregarDetalle(Servicio servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("El servicio a agregar no puede ser nulo.");
        }
        DetalleServicio detalle = new DetalleServicio(this, servicio);
        detalles.add(detalle);
    }

    public void removerDetalle(DetalleServicio detalle) {
        if (detalle != null && detalles.remove(detalle)) {
            detalle.setTurno(null);
        }
    }

    /**
     * Calcula la duración total del turno sumando las duraciones de todos los
     * servicios incluidos.
     */
    public int getDuracionTotal() {
        int total = 0;
        for (DetalleServicio d : detalles) {
            total += d.getDuracion();
        }
        return total;
    }

    /**
     * Calcula el precio total del turno como la suma de los precios históricos de
     * cada detalle.
     */
    public BigDecimal getPrecioTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleServicio d : detalles) {
            total = total.add(d.getPrecio());
        }
        return total;
    }

    /**
     * Confirma el turno si está en estado PENDIENTE.
     */
    public void confirmar() {
        if (this.estado != TipoEstado.PENDIENTE) {
            throw new ReglaNegocioException(
                    "Solo es posible confirmar un turno que esté PENDIENTE. Estado actual: " + this.estado);
        }
        this.estado = TipoEstado.CONFIRMADO;
    }

    /**
     * Marca el turno como ATENDIDO. Solo es posible si fue previamente CONFIRMADO.
     */
    public void atender() {
        if (this.estado != TipoEstado.CONFIRMADO) {
            throw new ReglaNegocioException(
                    "Un turno no puede pasar a ATENDIDO sin pasar previamente por CONFIRMADO. Estado actual: "
                            + this.estado);
        }
        this.estado = TipoEstado.ATENDIDO;
    }

    /**
     * Cancela el turno si se realiza con más de 24 horas de anticipación a la fecha
     * y hora programadas.
     * 
     * @param momentoSolicitud Momento en que se solicita la cancelación.
     */
    public void cancelar(LocalDateTime momentoSolicitud) {
        if (this.estado == TipoEstado.ATENDIDO) {
            throw new CancelacionInvalidaException("Un turno ATENDIDO no puede cancelarse.");
        }
        if (this.estado == TipoEstado.CANCELADO) {
            throw new CancelacionInvalidaException("El turno ya se encuentra CANCELADO.");
        }
        if (momentoSolicitud == null) {
            momentoSolicitud = LocalDateTime.now();
        }

        // Si faltan menos de 24 horas (o ya pasó la hora), la cancelación es rechazada
        Duration antelacion = Duration.between(momentoSolicitud, this.fechaHora);
        if (antelacion.toMinutes() < (24 * 60)) {
            throw new CancelacionInvalidaException(
                    "No es posible cancelar un turno con menos de 24 horas de anticipación. Faltan "
                            + antelacion.toHours() + " horas.");
        }

        this.estado = TipoEstado.CANCELADO;
    }

    public void cancelar() {
        cancelar(LocalDateTime.now());
    }

    /**
     * Comprueba si este turno se solapa con un intervalo de tiempo dado.
     */
    public boolean tieneSolapamientoCon(LocalDateTime otroInicio, int otraDuracion) {
        if (this.estado == TipoEstado.CANCELADO || otroInicio == null || otraDuracion <= 0) {
            return false;
        }
        LocalDateTime tInicio = this.fechaHora;
        LocalDateTime tFin = tInicio.plusMinutes(getDuracionTotal());

        LocalDateTime otroFin = otroInicio.plusMinutes(otraDuracion);

        return tInicio.isBefore(otroFin) && otroInicio.isBefore(tFin);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Turno turno = (Turno) o;
        return id != null && Objects.equals(id, turno.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Turno #" + id + " [" + estado + "] - " + fechaHora + " - " +
                (mascota != null ? mascota.getNombre() : "") + " con " +
                (veterinario != null ? veterinario.getNombreCompleto() : "");
    }
}
