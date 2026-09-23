package ar.edu.unam.poo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ar.edu.unam.poo.exception.EntidadNoEncontradaException;
import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.repository.ClienteRepository;
import ar.edu.unam.poo.repository.MascotaRepository;

public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final MascotaRepository mascotaRepository;

    public ClienteService() {
        this.clienteRepository = new ClienteRepository();
        this.mascotaRepository = new MascotaRepository();
    }

    public ClienteService(ClienteRepository clienteRepository, MascotaRepository mascotaRepository) {
        this.clienteRepository = clienteRepository;
        this.mascotaRepository = mascotaRepository;
    }

    public Cliente registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getApellido() == null || cliente.getApellido().isBlank()) {
            throw new ReglaNegocioException("El apellido del cliente es obligatorio.");
        }
        if (cliente.getDni() == null || cliente.getDni().isBlank()) {
            throw new ReglaNegocioException("El DNI del cliente es obligatorio.");
        }
        // Validar DNI único
        Optional<Cliente> existente = clienteRepository.findByDni(cliente.getDni().trim());
        if (existente.isPresent() && !existente.get().getId().equals(cliente.getId())) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el DNI: " + cliente.getDni());
        }
        if (cliente.getId() == null) {
            return clienteRepository.save(cliente);
        } else {
            return clienteRepository.update(cliente);
        }
    }

    public Mascota registrarMascota(Long clienteId, Mascota mascota) {
        if (clienteId == null) {
            throw new IllegalArgumentException("Debe especificarse el ID del cliente dueño.");
        }
        if (mascota == null) {
            throw new IllegalArgumentException("La mascota no puede ser nula.");
        }
        if (mascota.getNombre() == null || mascota.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre de la mascota es obligatorio.");
        }
        if (mascota.getFechaNacimiento() == null) {
            throw new ReglaNegocioException("La fecha de nacimiento de la mascota es obligatoria.");
        }
        if (mascota.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de nacimiento no puede ser futura.");
        }
        if (mascota.getEspecie() == null) {
            throw new ReglaNegocioException("La especie de la mascota es obligatoria.");
        }

        Cliente cliente = clienteRepository.findByIdWithMascotas(clienteId)
                .orElseThrow(() -> new EntidadNoEncontradaException("No se encontró el cliente con ID " + clienteId));

        cliente.agregarMascota(mascota);
        mascota.setCliente(cliente);

        if (mascota.getNroFicha() == null) {
            return mascotaRepository.save(mascota);
        } else {
            return mascotaRepository.update(mascota);
        }
    }

    public void darDeBajaMascota(Long nroFicha) {
        Mascota mascota = mascotaRepository.findById(nroFicha)
                .orElseThrow(
                        () -> new EntidadNoEncontradaException("No se encontró la mascota con ficha #" + nroFicha));
        mascota.setActivo(false);
        mascotaRepository.update(mascota);
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    public List<Cliente> buscarClientes(String query) {
        return clienteRepository.buscarPorTermino(query);
    }

    public Optional<Cliente> buscarClientePorId(Long id) {
        return clienteRepository.findByIdWithMascotas(id);
    }

    public List<Mascota> listarMascotasActivas() {
        return mascotaRepository.findActivas();
    }

    public List<Mascota> listarMascotasPorCliente(Long clienteId) {
        return mascotaRepository.findByCliente(clienteId);
    }

    public Optional<Mascota> buscarMascotaPorFicha(Long nroFicha) {
        return mascotaRepository.findById(nroFicha);
    }

    public List<Mascota> buscarMascotas(String query) {
        return mascotaRepository.buscarPorTermino(query);
    }
}
