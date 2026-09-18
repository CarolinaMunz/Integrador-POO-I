package ar.edu.unam.poo.service;

import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.repository.ServicioRepository;
import java.util.List;
import java.util.Optional;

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
        return servicioRepository.findAll();
    }

    public Optional<Servicio> buscarPorId(Long id) {
        return servicioRepository.findById(id);
    }
}
