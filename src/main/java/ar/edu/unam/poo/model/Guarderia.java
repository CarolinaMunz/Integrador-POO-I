package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Servicio de Guardería de Día para mascotas con control de cupos diarios.
 */
@Entity
@Table(name = "guarderias")
public class Guarderia extends Servicio {

    @Column(nullable = false)
    private Integer cuposDiarios;

    @Column(nullable = false)
    private Integer cuposOcupados = 0;

    public Guarderia() {
        super();
    }

    public Guarderia(String nombre, BigDecimal precio, Integer duracion, Integer cuposDiarios) {
        super(nombre, precio, duracion);
        this.cuposDiarios = cuposDiarios != null ? cuposDiarios : 10;
        this.cuposOcupados = 0;
    }

    public Integer getCuposDiarios() {
        return cuposDiarios;
    }

    public void setCuposDiarios(Integer cuposDiarios) {
        this.cuposDiarios = cuposDiarios;
    }

    public Integer getCuposOcupados() {
        return cuposOcupados;
    }

    public void setCuposOcupados(Integer cuposOcupados) {
        this.cuposOcupados = cuposOcupados;
    }

    /**
     * Verifica si aún hay cupos disponibles.
     */
    public boolean verificarCupo() {
        return cuposOcupados != null && cuposDiarios != null && cuposOcupados < cuposDiarios;
    }

    public void ocuparCupo() {
        if (!verificarCupo()) {
            throw new IllegalStateException("No hay cupos disponibles en la guardería.");
        }
        this.cuposOcupados++;
    }

    public void liberarCupo() {
        if (this.cuposOcupados != null && this.cuposOcupados > 0) {
            this.cuposOcupados--;
        }
    }

    @Override
    public boolean generarHistorial() {
        return false;
    }
}
