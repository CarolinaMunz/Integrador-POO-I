package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidad asociativa que registra cada servicio incluido en un turno,
 * congelando el precio y la duración al momento de su creación para
 * asegurar consistencia en reportes históricos.
 */
@Entity
@Table(name = "detalles_servicio")
public class DetalleServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioAlMomento;

    @Column(nullable = false)
    private Integer duracionAlMomento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "turno_id", nullable = false)
    private Turno turno;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    public DetalleServicio() {
    }

    public DetalleServicio(Turno turno, Servicio servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("El servicio no puede ser nulo.");
        }
        this.turno = turno;
        this.servicio = servicio;
        // Congelar precio y duración al momento de agregar al turno
        this.precioAlMomento = servicio.getPrecio();
        this.duracionAlMomento = servicio.getDuracion();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrecioAlMomento() {
        return precioAlMomento;
    }

    public void setPrecioAlMomento(BigDecimal precioAlMomento) {
        this.precioAlMomento = precioAlMomento;
    }

    public Integer getDuracionAlMomento() {
        return duracionAlMomento;
    }

    public void setDuracionAlMomento(Integer duracionAlMomento) {
        this.duracionAlMomento = duracionAlMomento;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public BigDecimal getPrecio() {
        return precioAlMomento != null ? precioAlMomento : BigDecimal.ZERO;
    }

    public int getDuracion() {
        return duracionAlMomento != null ? duracionAlMomento : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        DetalleServicio that = (DetalleServicio) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (servicio != null ? servicio.getNombre() : "Servicio") + " ($" + precioAlMomento + ", "
                + duracionAlMomento + " min)";
    }
}
