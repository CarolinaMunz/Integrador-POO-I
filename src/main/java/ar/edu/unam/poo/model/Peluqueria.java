package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Servicio de Peluquería Canina y Felina.
 */
@Entity
@Table(name = "peluquerias")
public class Peluqueria extends Servicio {

    @Column(length = 100)
    private String tipoCorte;

    public Peluqueria() {
        super();
    }

    public Peluqueria(String nombre, BigDecimal precio, Integer duracion, String tipoCorte) {
        super(nombre, precio, duracion);
        this.tipoCorte = tipoCorte;
    }

    public String getTipoCorte() {
        return tipoCorte;
    }

    public void setTipoCorte(String tipoCorte) {
        this.tipoCorte = tipoCorte;
    }

    @Override
    public boolean generarHistorial() {
        // En el enunciado: "mientras que otros, como la peluquería, pueden no
        // requerirlo obligatoriamente"
        return false;
    }
}
