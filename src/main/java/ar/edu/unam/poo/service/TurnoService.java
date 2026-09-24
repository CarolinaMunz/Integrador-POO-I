package ar.edu.unam.poo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ar.edu.unam.poo.exception.CupoLlenoException;
import ar.edu.unam.poo.exception.EntidadNoEncontradaException;
import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.exception.TurnoSolapadoException;
import ar.edu.unam.poo.exception.VacunaVigenteException;
import ar.edu.unam.poo.model.Consulta;
import ar.edu.unam.poo.model.DetalleServicio;
import ar.edu.unam.poo.model.Guarderia;
import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.model.Vacunacion;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.repository.HistorialMedicoRepository;
import ar.edu.unam.poo.repository.MascotaRepository;
import ar.edu.unam.poo.repository.ServicioRepository;
import ar.edu.unam.poo.repository.TurnoRepository;
import ar.edu.unam.poo.repository.VeterinarioRepository;

public class TurnoService {

    private final TurnoRepository turnoRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final ServicioRepository servicioRepository;
    private final HistorialMedicoRepository historialMedicoRepository;

    public TurnoService() {
        this.turnoRepository = new TurnoRepository();
        this.mascotaRepository = new MascotaRepository();
        this.veterinarioRepository = new VeterinarioRepository();
        this.servicioRepository = new ServicioRepository();
        this.historialMedicoRepository = new HistorialMedicoRepository();
    }

    public TurnoService(TurnoRepository turnoRepository, MascotaRepository mascotaRepository,
            VeterinarioRepository veterinarioRepository, ServicioRepository servicioRepository,
            HistorialMedicoRepository historialMedicoRepository) {
        this.turnoRepository = turnoRepository;
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
        this.servicioRepository = servicioRepository;
        this.historialMedicoRepository = historialMedicoRepository;
    }

    /**
     * Registra un nuevo turno aplicando todas las reglas de negocio del dominio.
     */
    public Turno agendarTurno(Long mascotaId, Long veterinarioId, LocalDateTime fechaHora, List<Servicio> servicios) {
        if (mascotaId == null) {
            throw new ReglaNegocioException(
                    "Una mascota debe pertenecer obligatoriamente a un cliente y asignarse al turno.");
        }
        if (veterinarioId == null) {
            throw new ReglaNegocioException("Debe asignarse un veterinario al turno.");
        }
        if (fechaHora == null) {
            throw new ReglaNegocioException("Debe indicarse la fecha y hora del turno.");
        }
        if (fechaHora.toLocalDate().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No se puede agendar un turno para una fecha pasada.");
        }
        if (servicios == null || servicios.isEmpty()) {
            throw new ReglaNegocioException(
                    "Un turno debe tener al menos un servicio asociado; no pueden existir turnos vacíos.");
        }

        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new EntidadNoEncontradaException("Mascota no encontrada: #" + mascotaId));

        Veterinario veterinario = veterinarioRepository.findById(veterinarioId)
                .orElseThrow(() -> new EntidadNoEncontradaException("Veterinario no encontrado: #" + veterinarioId));

        // Calcular duración estimada total sumando los servicios a incluir
        int duracionEstimadaTotal = servicios.stream().mapToInt(Servicio::getDuracion).sum();

        // 1. Validar que la mascota no tenga turnos solapados
        List<Turno> turnosMascotaDia = turnoRepository.findActivosPorMascotaYDia(mascotaId, fechaHora.toLocalDate());
        for (Turno t : turnosMascotaDia) {
            if (t.tieneSolapamientoCon(fechaHora, duracionEstimadaTotal)) {
                throw new TurnoSolapadoException("La mascota " + mascota.getNombre() +
                        " ya posee un turno asignado en ese horario (" + t.getFechaHora() + ").");
            }
        }

        // 2. Validar que el veterinario no tenga turnos solapados
        List<Turno> turnosVetDia = turnoRepository.findActivosPorVeterinarioYDia(veterinarioId,
                fechaHora.toLocalDate());
        for (Turno t : turnosVetDia) {
            if (t.tieneSolapamientoCon(fechaHora, duracionEstimadaTotal)) {
                throw new TurnoSolapadoException("El veterinario " + veterinario.getNombreCompleto() +
                        " ya posee un turno asignado que se solapa en el horario (" + t.getFechaHora() + ").");
            }
        }

        // 3. Validar que el veterinario brinde todos los servicios solicitados
        for (Servicio s : servicios) {
            if (!veterinario.brindaServicio(s)) {
                throw new ReglaNegocioException("El profesional " + veterinario.getNombreCompleto() +
                        " no está habilitado para brindar el servicio: " + s.getNombre() + ".");
            }
        }

        // 4. Validar reglas particulares de cada servicio
        for (Servicio s : servicios) {
            if (s instanceof Vacunacion vac) {
                validarVacunaNoVigente(mascota, vac.getTipoVacuna(), fechaHora.toLocalDate());
            } else if (s instanceof Guarderia guarderia) {
                if (!guarderia.verificarCupo()) {
                    throw new CupoLlenoException("No hay cupos disponibles en la guardería de día.");
                }
            }
        }

        // Crear la entidad Turno con su comportamiento rico
        Turno nuevoTurno = new Turno(fechaHora, mascota, veterinario);
        for (Servicio s : servicios) {
            nuevoTurno.agregarDetalle(s);
            if (s instanceof Guarderia guarderia) {
                guarderia.ocuparCupo();
                servicioRepository.update(guarderia);
            }
        }

        return turnoRepository.save(nuevoTurno);
    }

    /**
     * Valida que la mascota no posea la vacuna ya vigente según su periodicidad.
     */
    public void validarVacunaNoVigente(Mascota mascota, TipoVacuna tipoVacuna, LocalDate fechaPropuesta) {
        if (tipoVacuna == null)
            return;

        List<HistorialMedico> historiales = historialMedicoRepository.findByMascota(mascota.getNroFicha());
        for (HistorialMedico h : historiales) {
            if (h.filtrarPorTipoVacuna(tipoVacuna)) {
                LocalDate fechaUltimaAplicacion = h.getFechaAtencion().toLocalDate();
                if (tipoVacuna.estaVigente(fechaUltimaAplicacion, fechaPropuesta)) {
                    LocalDate fechaVencimiento = tipoVacuna.getFechaVencimiento(fechaUltimaAplicacion);
                    throw new VacunaVigenteException("La mascota " + mascota.getNombre() +
                            " ya cuenta con la vacuna " + tipoVacuna.getNombreComercial() +
                            " al día. Está vigente hasta el " + fechaVencimiento + ".");
                }
            }
        }
    }

    public Turno confirmarTurno(Long turnoId) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new EntidadNoEncontradaException("Turno #" + turnoId + " no encontrado."));

        turno.confirmar();
        return turnoRepository.update(turno);
    }

    public Turno atenderTurno(Long turnoId, String diagnostico, String tratamiento, String observaciones) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new EntidadNoEncontradaException("Turno #" + turnoId + " no encontrado."));

        turno.atender();

        // Actualizar diagnósticos en las consultas médicas incluidas
        for (DetalleServicio ds : turno.getDetalles()) {
            if (ds.getServicio() instanceof Consulta c) {
                c.registrarDiagnostico(diagnostico, tratamiento);
                servicioRepository.update(c);
            } else if (ds.getServicio() instanceof Vacunacion vac) {
                vac.setFechaAplicacion(turno.getFechaHora().toLocalDate());
                servicioRepository.update(vac);
            }
        }

        // Crear registro en historial médico
        HistorialMedico hm = new HistorialMedico(turno, diagnostico, tratamiento, observaciones);
        historialMedicoRepository.save(hm);
        turno.setHistorialMedico(hm);

        return turnoRepository.update(turno);
    }

    public Turno cancelarTurno(Long turnoId) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new EntidadNoEncontradaException("Turno #" + turnoId + " no encontrado."));

        turno.cancelar(LocalDateTime.now());

        // Si incluía guardería, liberar el cupo reservado
        for (DetalleServicio ds : turno.getDetalles()) {
            if (ds.getServicio() instanceof Guarderia g) {
                g.liberarCupo();
                servicioRepository.update(g);
            }
        }

        return turnoRepository.update(turno);
    }

    public List<Turno> listarTurnosPorFecha(LocalDate fecha) {
        if (fecha == null) {
            fecha = LocalDate.now();
        }
        return turnoRepository.findByFecha(fecha);
    }

    public List<Turno> listarTodosLosTurnos() {
        return turnoRepository.findAllConDetalles();
    }

    public List<Turno> listarTurnosPorRango(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            return listarTodosLosTurnos();
        }
        return turnoRepository.findByRango(desde, hasta);
    }

    public Optional<Turno> buscarTurnoPorId(Long id) {
        return turnoRepository.findById(id);
    }
}
