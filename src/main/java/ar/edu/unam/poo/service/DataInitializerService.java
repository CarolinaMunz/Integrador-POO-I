package ar.edu.unam.poo.service;

import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.Consulta;
import ar.edu.unam.poo.model.EspecieAnimal;
import ar.edu.unam.poo.model.Especialidad;
import ar.edu.unam.poo.model.Guarderia;
import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Peluqueria;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.model.Vacunacion;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.repository.ClienteRepository;
import ar.edu.unam.poo.repository.HistorialMedicoRepository;
import ar.edu.unam.poo.repository.MascotaRepository;
import ar.edu.unam.poo.repository.ServicioRepository;
import ar.edu.unam.poo.repository.TurnoRepository;
import ar.edu.unam.poo.repository.VeterinarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Carga únicamente los datos iniciales de prueba limpios cuando la base de datos está vacía.
 */
public class DataInitializerService {

    private final VeterinarioRepository vetRepo = new VeterinarioRepository();
    private final ServicioRepository servRepo = new ServicioRepository();
    private final ClienteRepository cliRepo = new ClienteRepository();
    private final TurnoRepository turnoRepo = new TurnoRepository();
    private final HistorialMedicoRepository histRepo = new HistorialMedicoRepository();

    public void inicializarSiEsNecesario() {
        if (!vetRepo.findAll().isEmpty()) {
            return; // La base de datos ya contiene datos, no duplicar nada
        }

        System.out.println("Inicializando base de datos con datos limpios de prueba...");

        // 1. Tipos de Vacuna
        TipoVacuna tvAntirrabica = new TipoVacuna("Rabisin / Antirrábica", "Rabia", 12);
        servRepo.save(tvAntirrabica);

        TipoVacuna tvSextuple = new TipoVacuna("Nobivac DHPPiL (Séxtuple)",
                "Moquillo, Hepatitis, Parvovirus, Parainfluenza, Leptospirosis", 12);
        servRepo.save(tvSextuple);

        TipoVacuna tvTripleFelina = new TipoVacuna("Felocell CVR (Triple Felina)",
                "Rinotraqueítis, Calicivirus, Panleucopenia", 12);
        servRepo.save(tvTripleFelina);

        // 2. Catálogo de Servicios
        Consulta consultaGeneral = new Consulta("Consulta Médica General", new BigDecimal("15000.00"), 30);
        servRepo.save(consultaGeneral);

        Vacunacion vacAntirrabica = new Vacunacion("Vacunación Antirrábica Anual", new BigDecimal("12000.00"), 15,
                tvAntirrabica, 1);
        servRepo.save(vacAntirrabica);

        Vacunacion vacSextuple = new Vacunacion("Vacunación Séxtuple Canina", new BigDecimal("18000.00"), 20,
                tvSextuple, 1);
        servRepo.save(vacSextuple);

        Vacunacion vacTripleFelina = new Vacunacion("Vacunación Triple Felina", new BigDecimal("16000.00"), 15,
                tvTripleFelina, 1);
        servRepo.save(vacTripleFelina);

        Peluqueria peluCanina = new Peluqueria("Peluquería Canina Completa", new BigDecimal("20000.00"), 60,
                "Corte higiénico y baño");
        servRepo.save(peluCanina);

        Guarderia guarderiaDia = new Guarderia("Guardería de Día", new BigDecimal("14000.00"), 240, 10);
        servRepo.save(guarderiaDia);

        // 3. Veterinarios y sus Servicios Asociados
        Veterinario v1 = new Veterinario("Carlos", "Gómez", "28345678", "3764-123456", "cgomez@vet.com", "MP-1045");
        v1.agregarEspecialidad(Especialidad.MEDICINA_INTERNA);
        v1.agregarEspecialidad(Especialidad.CIRUGIA);
        v1.agregarServicio(consultaGeneral);
        v1.agregarServicio(vacAntirrabica);
        v1.agregarServicio(vacSextuple);
        v1.agregarServicio(vacTripleFelina);
        vetRepo.save(v1);

        Veterinario v2 = new Veterinario("Mariana", "Fernández", "32987654", "3764-654321", "mfernandez@vet.com",
                "MP-2089");
        v2.agregarEspecialidad(Especialidad.MEDICINA_INTERNA);
        v2.agregarEspecialidad(Especialidad.PELUQUERIA);
        v2.agregarServicio(consultaGeneral);
        v2.agregarServicio(vacAntirrabica);
        v2.agregarServicio(vacSextuple);
        v2.agregarServicio(vacTripleFelina);
        v2.agregarServicio(peluCanina);
        v2.agregarServicio(guarderiaDia);
        vetRepo.save(v2);

        Veterinario v3 = new Veterinario("Roberto", "Silva", "25678912", "3764-789012", "rsilva@vet.com", "MP-0912");
        v3.agregarEspecialidad(Especialidad.MEDICINA_ANIMALES_DE_GRANJA);
        v3.agregarEspecialidad(Especialidad.CIRUGIA);
        v3.agregarServicio(consultaGeneral);
        vetRepo.save(v3);

        // 4. Clientes y Mascotas
        Cliente c1 = new Cliente("Carolina", "Münz", "40123456", "3764-112233", "carolina@mail.com");
        Mascota m1 = new Mascota("Milo", "Golden Retriever", LocalDate.now().minusYears(3), EspecieAnimal.PERRO, c1);
        Mascota m2 = new Mascota("Luna", "Siamés", LocalDate.now().minusYears(2), EspecieAnimal.GATO, c1);
        c1.agregarMascota(m1);
        c1.agregarMascota(m2);
        cliRepo.save(c1);

        Cliente c2 = new Cliente("Juan", "Pérez", "35890123", "3764-445566", "juan.perez@mail.com");
        Mascota m3 = new Mascota("Thor", "Bulldog Francés", LocalDate.now().minusYears(1).minusMonths(4),
                EspecieAnimal.PERRO, c2);
        c2.agregarMascota(m3);
        cliRepo.save(c2);

        // 5. Turnos y atenciones médicas
        // a) Vacunación VIGENTE para Milo (aplicada hace 15 días)
        Turno turnoVigente = new Turno(LocalDateTime.now().minusDays(15).withHour(10).withMinute(0), m1, v1);
        turnoVigente.agregarDetalle(consultaGeneral);
        turnoVigente.agregarDetalle(vacAntirrabica);
        turnoVigente.confirmar();
        turnoVigente.atender();
        turnoRepo.save(turnoVigente);

        HistorialMedico hmVigente = new HistorialMedico(turnoVigente,
                "Control clínico de rutina. Excelente estado físico y peso adecuado (28kg).",
                "Continuar con alimento premium balanceado. Aplicación de refuerzo antirrábico anual.",
                "Próximo control anual.");
        histRepo.save(hmVigente);
        turnoVigente.setHistorialMedico(hmVigente);
        turnoRepo.update(turnoVigente);

        // b) Vacunación VENCIDA para Luna (Triple Felina aplicada hace 14 meses)
        Turno turnoVencida = new Turno(LocalDateTime.now().minusMonths(14).withHour(11).withMinute(30), m2, v2);
        turnoVencida.agregarDetalle(consultaGeneral);
        turnoVencida.agregarDetalle(vacTripleFelina);
        turnoVencida.confirmar();
        turnoVencida.atender();
        turnoRepo.save(turnoVencida);

        HistorialMedico hmVencida = new HistorialMedico(turnoVencida,
                "Examen clínico general felino. Dientes limpios y pelaje brillante.",
                "Aplicación de vacuna Triple Felina (Felocell CVR).",
                "Requiere refuerzo anual.");
        histRepo.save(hmVencida);
        turnoVencida.setHistorialMedico(hmVencida);
        turnoRepo.update(turnoVencida);

        // c) Vacunación PRÓXIMA A VENCER para Thor (Séxtuple aplicada hace 11 meses y 20 días)
        Turno turnoProxima = new Turno(LocalDateTime.now().minusMonths(12).plusDays(10).withHour(16).withMinute(0), m3, v1);
        turnoProxima.agregarDetalle(consultaGeneral);
        turnoProxima.agregarDetalle(vacSextuple);
        turnoProxima.confirmar();
        turnoProxima.atender();
        turnoRepo.save(turnoProxima);

        HistorialMedico hmProxima = new HistorialMedico(turnoProxima,
                "Control pediátrico y plan vacunal.",
                "Aplicación de dosis séxtuple canina Nobivac DHPPiL.",
                "Revisión y revacunación al año.");
        histRepo.save(hmProxima);
        turnoProxima.setHistorialMedico(hmProxima);
        turnoRepo.update(turnoProxima);

        // d) Turno confirmado para hoy
        Turno turnoHoy = new Turno(LocalDateTime.now().withHour(16).withMinute(30), m2, v2);
        turnoHoy.agregarDetalle(consultaGeneral);
        turnoHoy.confirmar();
        turnoRepo.save(turnoHoy);

        // e) Turno pendiente para mañana con peluquería
        Turno turnoManana = new Turno(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0), m3, v2);
        turnoManana.agregarDetalle(peluCanina);
        turnoRepo.save(turnoManana);

        System.out.println("Datos iniciales cargados limpiamente.");
    }
}
