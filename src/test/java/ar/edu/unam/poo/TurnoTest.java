package ar.edu.unam.poo;

import ar.edu.unam.poo.exception.CancelacionInvalidaException;
import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.Consulta;
import ar.edu.unam.poo.model.EspecieAnimal;
import ar.edu.unam.poo.model.Especialidad;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Peluqueria;
import ar.edu.unam.poo.model.TipoEstado;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.model.Veterinario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TurnoTest {

    private Cliente cliente;
    private Mascota mascota;
    private Veterinario veterinario;
    private Consulta consulta;
    private Peluqueria peluqueria;

    @BeforeEach
    public void setUp() {
        cliente = new Cliente("Juan", "García", "30111222", "3764-111111", "juan@test.com");
        mascota = new Mascota("Firulais", "Mestizo", LocalDate.now().minusYears(4), EspecieAnimal.PERRO, cliente);
        cliente.agregarMascota(mascota);

        veterinario = new Veterinario("Laura", "Benítez", "33444555", "3764-222222", "laura@vet.com", "MP-555");
        veterinario.agregarEspecialidad(Especialidad.MEDICINA_INTERNA);

        consulta = new Consulta("Consulta General", new BigDecimal("10000.00"), 30);
        peluqueria = new Peluqueria("Baño y Corte", new BigDecimal("15000.00"), 45, "Corte general");
    }

    @Test
    @DisplayName("Cálculo de duración total sumando todos los servicios del turno")
    public void testCalculoDuracionTotal() {
        Turno turno = new Turno(LocalDateTime.now().plusDays(3), mascota, veterinario);
        turno.agregarDetalle(consulta);    // 30 min
        turno.agregarDetalle(peluqueria);  // 45 min

        assertEquals(75, turno.getDuracionTotal());
    }

    @Test
    @DisplayName("Conservación de precios históricos ante modificaciones del catálogo")
    public void testPreciosHistoricos() {
        Turno turno = new Turno(LocalDateTime.now().plusDays(3), mascota, veterinario);
        turno.agregarDetalle(consulta);    // $10000
        turno.agregarDetalle(peluqueria);  // $15000

        assertEquals(new BigDecimal("25000.00"), turno.getPrecioTotal());

        // Si el precio base del catálogo aumenta más adelante...
        consulta.setPrecio(new BigDecimal("22000.00"));
        peluqueria.setPrecio(new BigDecimal("30000.00"));

        // El turno ya registrado debe conservar su precio congelado histórico original ($25000)
        assertEquals(new BigDecimal("25000.00"), turno.getPrecioTotal(),
                "El precio total del turno debe reflejar el precio al momento de creación.");
    }

    @Test
    @DisplayName("Transición de estados: No permite pasar de PENDIENTE a ATENDIDO directamente")
    public void testFlujoEstadosInvalido() {
        Turno turno = new Turno(LocalDateTime.now().plusDays(2), mascota, veterinario);
        turno.agregarDetalle(consulta);

        assertEquals(TipoEstado.PENDIENTE, turno.getEstado());

        // Intentar atender sin confirmar debe lanzar excepción de regla de negocio
        assertThrows(ReglaNegocioException.class, turno::atender,
                "No debe permitir atender un turno sin haber sido confirmado previamente.");
    }

    @Test
    @DisplayName("Transición de estados correcta: PENDIENTE -> CONFIRMADO -> ATENDIDO")
    public void testFlujoEstadosValido() {
        Turno turno = new Turno(LocalDateTime.now().plusDays(2), mascota, veterinario);
        turno.agregarDetalle(consulta);

        turno.confirmar();
        assertEquals(TipoEstado.CONFIRMADO, turno.getEstado());

        turno.atender();
        assertEquals(TipoEstado.ATENDIDO, turno.getEstado());
    }

    @Test
    @DisplayName("Cancelación permitida con más de 24 horas de antelación")
    public void testCancelacionConMasDe24Horas() {
        LocalDateTime fechaTurno = LocalDateTime.now().plusHours(48);
        Turno turno = new Turno(fechaTurno, mascota, veterinario);
        turno.agregarDetalle(consulta);

        // Cancelamos 48 horas antes
        turno.cancelar(LocalDateTime.now());
        assertEquals(TipoEstado.CANCELADO, turno.getEstado());
    }

    @Test
    @DisplayName("Cancelación rechazada con menos de 24 horas de antelación")
    public void testCancelacionConMenosDe24Horas() {
        LocalDateTime fechaTurno = LocalDateTime.now().plusHours(12);
        Turno turno = new Turno(fechaTurno, mascota, veterinario);
        turno.agregarDetalle(consulta);

        // Intentar cancelar faltando solo 12 horas debe fallar
        assertThrows(CancelacionInvalidaException.class, () -> turno.cancelar(LocalDateTime.now()),
                "Debe lanzar CancelacionInvalidaException si faltan menos de 24 horas.");
    }

    @Test
    @DisplayName("Un turno ATENDIDO no puede cancelarse")
    public void testNoSePuedeCancelarTurnoAtendido() {
        Turno turno = new Turno(LocalDateTime.now().plusDays(3), mascota, veterinario);
        turno.agregarDetalle(consulta);
        turno.confirmar();
        turno.atender();

        assertThrows(CancelacionInvalidaException.class, () -> turno.cancelar(LocalDateTime.now()),
                "Un turno ATENDIDO no puede cancelarse.");
    }

    @Test
    @DisplayName("Detección de solapamiento de horarios entre turnos")
    public void testDeteccionSolapamiento() {
        LocalDateTime inicio = LocalDateTime.of(2026, 10, 15, 10, 0);
        Turno turno1 = new Turno(inicio, mascota, veterinario);
        turno1.agregarDetalle(consulta); // 30 min -> de 10:00 a 10:30

        // Turno que inicia a las 10:15 (solapa con 10:00 - 10:30)
        assertTrue(turno1.tieneSolapamientoCon(LocalDateTime.of(2026, 10, 15, 10, 15), 30));

        // Turno que inicia a las 10:30 (no solapa, inicia inmediatamente al terminar)
        assertFalse(turno1.tieneSolapamientoCon(LocalDateTime.of(2026, 10, 15, 10, 30), 30));

        // Turno en otro horario (11:00)
        assertFalse(turno1.tieneSolapamientoCon(LocalDateTime.of(2026, 10, 15, 11, 0), 30));
    }

    @Test
    @DisplayName("Verificación de periodicidad y vigencia de vacunas")
    public void testVigenciaVacuna() {
        TipoVacuna tipoVacuna = new TipoVacuna("Antirrábica", "Rabia", 12); // periodicidad: 12 meses
        LocalDate fechaAplicacion = LocalDate.of(2026, 1, 10);

        // A los 6 meses de aplicada, sigue vigente
        LocalDate fechaConsulta6Meses = LocalDate.of(2026, 7, 10);
        assertTrue(tipoVacuna.estaVigente(fechaAplicacion, fechaConsulta6Meses));

        // A los 13 meses de aplicada, ya venció
        LocalDate fechaConsulta13Meses = LocalDate.of(2027, 2, 10);
        assertFalse(tipoVacuna.estaVigente(fechaAplicacion, fechaConsulta13Meses));
    }

    @Test
    @DisplayName("Cálculo de edad de la mascota")
    public void testCalculoEdadMascota() {
        Mascota m = new Mascota("Puppy", "Caniche", LocalDate.now().minusYears(5), EspecieAnimal.PERRO, cliente);
        assertEquals(5, m.calcularEdad());
    }
}
