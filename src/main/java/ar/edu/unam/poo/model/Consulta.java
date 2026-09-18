package ar.edu.unam.poo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Servicio de Consulta médica general. Permite registrar diagnóstico y
 * tratamiento,
 * y genera siempre una entrada en el historial médico de la mascota.
 */
@Entity
@Table(name = "consultas")
public class Consulta extends Servicio {

    @Column(length = 1000)
    private String diagnostico;

    @Column(length = 1000)
    private String tratamiento;

    public Consulta() {
        super();
    }

    public Consulta(String nombre, BigDecimal precio, Integer duracion) {
        super(nombre, precio, duracion);
    }

    public Consulta(String nombre, BigDecimal precio, Integer duracion, String diagnostico, String tratamiento) {
        super(nombre, precio, duracion);
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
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

    public void registrarDiagnostico(String diagnostico, String tratamiento) {
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
    }

    @Override
    public boolean generarHistorial() {
        return true;
    }
}
