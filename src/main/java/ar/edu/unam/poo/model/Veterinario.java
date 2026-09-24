package ar.edu.unam.poo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Representa a un profesional veterinario de la clínica.
 */
@Entity
@Table(name = "veterinarios")
public class Veterinario extends Persona {

    @Column(nullable = false, unique = true, length = 50)
    private String matricula;

    @Column(nullable = false)
    private boolean activo = true;

    @ElementCollection(targetClass = Especialidad.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "veterinario_especialidades", joinColumns = @JoinColumn(name = "veterinario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "especialidad", length = 40)
    private Set<Especialidad> especialidades = new HashSet<>();

    @jakarta.persistence.ManyToMany(fetch = FetchType.EAGER)
    @jakarta.persistence.JoinTable(name = "veterinario_servicios",
            joinColumns = @JoinColumn(name = "veterinario_id"),
            inverseJoinColumns = @JoinColumn(name = "servicio_id"))
    private Set<Servicio> servicios = new HashSet<>();

    @OneToMany(mappedBy = "veterinario", fetch = FetchType.LAZY)
    private List<Turno> turnos = new ArrayList<>();

    public Veterinario() {
        super();
    }

    public Veterinario(String nombre, String apellido, String dni, String telefono, String email, String matricula) {
        super(nombre, apellido, dni, telefono, email);
        this.matricula = matricula;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Set<Especialidad> getEspecialidades() {
        return Collections.unmodifiableSet(especialidades);
    }

    public void agregarEspecialidad(Especialidad especialidad) {
        if (especialidad != null) {
            this.especialidades.add(especialidad);
        }
    }

    public void removerEspecialidad(Especialidad especialidad) {
        this.especialidades.remove(especialidad);
    }

    public Set<Servicio> getServicios() {
        return Collections.unmodifiableSet(servicios);
    }

    public void agregarServicio(Servicio servicio) {
        if (servicio != null) {
            this.servicios.add(servicio);
        }
    }

    public void removerServicio(Servicio servicio) {
        if (servicio != null) {
            this.servicios.remove(servicio);
        }
    }

    public void limpiarServicios() {
        this.servicios.clear();
    }

    public boolean brindaServicio(Servicio servicio) {
        if (servicio == null) {
            return false;
        }
        return this.servicios.stream()
                .anyMatch(s -> s.getId() != null && s.getId().equals(servicio.getId()));
    }

    public boolean brindaTodosLosServicios(java.util.Collection<Servicio> serviciosRequeridos) {
        if (serviciosRequeridos == null || serviciosRequeridos.isEmpty()) {
            return true;
        }
        for (Servicio requerido : serviciosRequeridos) {
            if (!brindaServicio(requerido)) {
                return false;
            }
        }
        return true;
    }

    public List<Turno> getTurnos() {
        return Collections.unmodifiableList(turnos);
    }

    public void agregarTurno(Turno turno) {
        if (turno != null && !turnos.contains(turno)) {
            turnos.add(turno);
            turno.setVeterinario(this);
        }
    }

    /**
     * Valida si el veterinario tiene algún turno asignado que se solape en el
     * tiempo.
     * Solo se consideran turnos activos (PENDIENTE o CONFIRMADO, o ATENDIDO). Los
     * cancelados liberan horario.
     */
    public boolean tieneTurnoSolapado(LocalDateTime inicio, int duracionMinutos) {
        if (inicio == null || duracionMinutos <= 0) {
            return false;
        }
        LocalDateTime fin = inicio.plusMinutes(duracionMinutos);

        for (Turno t : turnos) {
            // Ignorar turnos cancelados
            if (t.getEstado() == TipoEstado.CANCELADO) {
                continue;
            }
            LocalDateTime tInicio = t.getFechaHora();
            LocalDateTime tFin = tInicio.plusMinutes(t.getDuracionTotal());

            // Dos intervalos [A, B] y [C, D] se solapan si A < D y C < B
            if (inicio.isBefore(tFin) && tInicio.isBefore(fin)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Retorna todos los turnos del veterinario para una fecha específica.
     */
    public List<Turno> getTurnosPorFecha(LocalDate fecha) {
        List<Turno> resultado = new ArrayList<>();
        if (fecha == null) {
            return resultado;
        }
        for (Turno t : turnos) {
            if (t.getFechaHora() != null && t.getFechaHora().toLocalDate().equals(fecha)) {
                resultado.add(t);
            }
        }
        return resultado;
    }
}
