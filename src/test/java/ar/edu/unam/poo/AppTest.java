package ar.edu.unam.poo;

import org.junit.jupiter.api.Test;
import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.EspecieAnimal;
import ar.edu.unam.poo.model.Mascota;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppTest {

    @Test
    public void testApp() {
        assertTrue(true);
    }

    @Test
    public void testClientePuedeAgregarMultiplesMascotasSinId() {
        Cliente c = new Cliente("Test", "User", "12345678", "3764-000000", "test@test.com");
        Mascota m1 = new Mascota("Milo", "Golden", LocalDate.now(), EspecieAnimal.PERRO, c);
        Mascota m2 = new Mascota("Luna", "Siamés", LocalDate.now(), EspecieAnimal.GATO, c);

        assertNotEquals(m1, m2, "Dos mascotas no persistidas distintas no deben ser iguales");

        c.agregarMascota(m1);
        c.agregarMascota(m2);

        assertEquals(2, c.getMascotas().size(), "El cliente debe contener ambas mascotas");
    }
}
