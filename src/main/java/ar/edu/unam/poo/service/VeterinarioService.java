package ar.edu.unam.poo.service;

import java.util.List;
import java.util.Optional;

import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.repository.VeterinarioRepository;

public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;

    public VeterinarioService() {
        this.veterinarioRepository = new VeterinarioRepository();
    }

    public VeterinarioService(VeterinarioRepository veterinarioRepository) {
        this.veterinarioRepository = veterinarioRepository;
    }

    public Veterinario registrarVeterinario(Veterinario veterinario) {
        if (veterinario == null) {
            throw new IllegalArgumentException("El veterinario no puede ser nulo.");
        }
        if (veterinario.getMatricula() == null || veterinario.getMatricula().isBlank()) {
            throw new ReglaNegocioException("La matrícula del veterinario es obligatoria.");
        }
        Optional<Veterinario> existente = veterinarioRepository.findByMatricula(veterinario.getMatricula().trim());
        if (existente.isPresent() && !existente.get().getId().equals(veterinario.getId())) {
            throw new ReglaNegocioException("Ya existe un veterinario con la matrícula: " + veterinario.getMatricula());
        }

        if (veterinario.getId() == null) {
            return veterinarioRepository.save(veterinario);
        } else {
            return veterinarioRepository.update(veterinario);
        }
    }

    public List<Veterinario> listarVeterinarios() {
        return veterinarioRepository.findActivos();
    }

    public List<Veterinario> listarVeterinariosPorServicios(List<ar.edu.unam.poo.model.Servicio> servicios) {
        List<Veterinario> todos = listarVeterinarios();
        if (servicios == null || servicios.isEmpty()) {
            return todos;
        }
        return todos.stream()
                .filter(v -> v.brindaTodosLosServicios(servicios))
                .toList();
    }

    public Optional<Veterinario> buscarPorId(Long id) {
        return veterinarioRepository.findById(id);
    }

    public void darDeBajaVeterinario(Long id) {
        Veterinario veterinario = veterinarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el veterinario con ID " + id));
        veterinario.setActivo(false);
        veterinarioRepository.update(veterinario);
    }
}
