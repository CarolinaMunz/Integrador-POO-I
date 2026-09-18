package ar.edu.unam.poo.service;

import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.repository.HistorialMedicoRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class HistorialService {

    private final HistorialMedicoRepository historialMedicoRepository;

    public HistorialService() {
        this.historialMedicoRepository = new HistorialMedicoRepository();
    }

    public HistorialService(HistorialMedicoRepository historialMedicoRepository) {
        this.historialMedicoRepository = historialMedicoRepository;
    }

    public List<HistorialMedico> obtenerHistorialPorMascota(Long nroFicha) {
        return historialMedicoRepository.findByMascota(nroFicha);
    }

    public List<HistorialMedico> obtenerHistorialFiltrado(Long nroFicha, LocalDate desde, LocalDate hasta,
            Servicio servicioFiltro) {
        List<HistorialMedico> lista = historialMedicoRepository.findByFiltros(nroFicha, desde, hasta);
        if (servicioFiltro != null) {
            return lista.stream()
                    .filter(h -> h.filtrarPorServicio(servicioFiltro))
                    .collect(Collectors.toList());
        }
        return lista;
    }
}
