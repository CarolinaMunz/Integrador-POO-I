package ar.edu.unam.poo.service;

import ar.edu.unam.poo.model.DetalleServicio;
import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Vacunacion;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.repository.HistorialMedicoRepository;
import ar.edu.unam.poo.repository.MascotaRepository;
import ar.edu.unam.poo.repository.ServicioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VacunacionService {

    private final MascotaRepository mascotaRepository;
    private final ServicioRepository servicioRepository;
    private final HistorialMedicoRepository historialMedicoRepository;

    public VacunacionService() {
        this.mascotaRepository = new MascotaRepository();
        this.servicioRepository = new ServicioRepository();
        this.historialMedicoRepository = new HistorialMedicoRepository();
    }

    public VacunacionService(MascotaRepository mascotaRepository, ServicioRepository servicioRepository,
            HistorialMedicoRepository historialMedicoRepository) {
        this.mascotaRepository = mascotaRepository;
        this.servicioRepository = servicioRepository;
        this.historialMedicoRepository = historialMedicoRepository;
    }

    /**
     * Retorna todas las aplicaciones de vacunas registradas en la historia clínica
     * de todas las mascotas (historial completo de dosis aplicadas).
     */
    public List<AplicacionVacunaDTO> listarTodasLasVacunasAplicadas() {
        List<AplicacionVacunaDTO> lista = new ArrayList<>();
        List<HistorialMedico> historiales = historialMedicoRepository.findAllConDetalles();

        for (HistorialMedico hm : historiales) {
            if (hm.getTurno() != null && hm.getTurno().getDetalles() != null) {
                Veterinario vet = hm.getTurno().getVeterinario();
                LocalDate fechaAplicacion = hm.getFechaAtencion().toLocalDate();

                for (DetalleServicio ds : hm.getTurno().getDetalles()) {
                    if (ds.getServicio() instanceof Vacunacion vac) {
                        TipoVacuna tv = vac.getTipoVacuna();
                        LocalDate fechaVencimiento = tv != null ? tv.getFechaVencimiento(fechaAplicacion) : null;

                        AplicacionVacunaDTO dto = new AplicacionVacunaDTO(
                                hm.getMascota(),
                                tv,
                                vac.getNombre(),
                                fechaAplicacion,
                                fechaVencimiento,
                                vet,
                                hm.getDiagnostico(),
                                hm.getTratamiento(),
                                hm.getObservaciones()
                        );
                        lista.add(dto);
                    }
                }
            }
        }
        return lista;
    }

    /**
     * Retorna el estado de alerta preventiva para cada tipo de vacuna según la última
     * dosis aplicada en cada mascota activa.
     */
    public List<AlertaVacunacion> obtenerAlertasVacunacion() {
        List<AlertaVacunacion> alertas = new ArrayList<>();
        List<Mascota> mascotas = mascotaRepository.findActivas();
        List<TipoVacuna> tiposVacuna = servicioRepository.findAllTiposVacuna();

        for (Mascota m : mascotas) {
            List<HistorialMedico> historial = historialMedicoRepository.findByMascota(m.getNroFicha());
            // Determinar la última aplicación de cada tipo de vacuna para esta mascota
            Map<Long, LocalDate> ultimaAplicacionPorVacuna = new HashMap<>();

            for (HistorialMedico hm : historial) {
                if (hm.getTurno() != null) {
                    for (DetalleServicio ds : hm.getTurno().getDetalles()) {
                        if (ds.getServicio() instanceof Vacunacion vac && vac.getTipoVacuna() != null) {
                            Long tvId = vac.getTipoVacuna().getId();
                            LocalDate fecha = hm.getFechaAtencion().toLocalDate();
                            if (!ultimaAplicacionPorVacuna.containsKey(tvId)
                                    || fecha.isAfter(ultimaAplicacionPorVacuna.get(tvId))) {
                                ultimaAplicacionPorVacuna.put(tvId, fecha);
                            }
                        }
                    }
                }
            }

            for (TipoVacuna tv : tiposVacuna) {
                if (ultimaAplicacionPorVacuna.containsKey(tv.getId())) {
                    LocalDate ultima = ultimaAplicacionPorVacuna.get(tv.getId());
                    LocalDate vencimiento = tv.getFechaVencimiento(ultima);
                    AlertaVacunacion alerta = new AlertaVacunacion(m, tv, ultima, vencimiento);
                    if (alerta.isVencida() || alerta.isProximaAVencer()) {
                        alertas.add(alerta);
                    }
                }
            }
        }

        return alertas;
    }

    /**
     * Crea un nuevo servicio de vacunación en el catálogo.
     */
    public Vacunacion registrarNuevoServicioVacunacion(String nombre, BigDecimal precio, int duracion,
            TipoVacuna tipoVacuna, int dosis) {
        Vacunacion vac = new Vacunacion(nombre, precio, duracion, tipoVacuna, dosis);
        return servicioRepository.save(vac);
    }

    public List<TipoVacuna> listarTiposVacuna() {
        return servicioRepository.findAllTiposVacuna();
    }

    public TipoVacuna registrarTipoVacuna(TipoVacuna tipoVacuna) {
        if (tipoVacuna.getId() == null) {
            return servicioRepository.save(tipoVacuna);
        } else {
            return servicioRepository.update(tipoVacuna);
        }
    }
}
