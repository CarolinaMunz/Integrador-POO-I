package ar.edu.unam.poo.service;


import java.util.List;
import java.util.Optional;

import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.repository.ServicioRepository;

public class ServicioService {

    private final ServicioRepository servicioRepository;

    public ServicioService() {
        this.servicioRepository = new ServicioRepository();
    }

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    public Servicio registrarServicio(Servicio servicio) {
        if (servicio.getId() == null) {
            return servicioRepository.save(servicio);
        } else {
            return servicioRepository.update(servicio);
        }
    }

    public List<Servicio> listarServicios() {
        return servicioRepository.findActivos();
    }

    public Optional<Servicio> buscarPorId(Long id) {
        return servicioRepository.findById(id);
    }

    public void darDeBajaServicio(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el servicio con ID " + id));
        servicio.setActivo(false);
        servicioRepository.update(servicio);
    }
}
