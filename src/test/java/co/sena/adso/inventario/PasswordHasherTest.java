package co.sena.adso.inventario;

import co.sena.adso.inventario.security.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void generaHashConSalYValidaLaContrasenaCorrecta() {
        PasswordHasher.ResultadoHash resultado = PasswordHasher.generar("Clave123*");

        assertTrue(PasswordHasher.verificar("Clave123*", resultado.hash(), resultado.salt()));
        assertFalse(PasswordHasher.verificar("clave123*", resultado.hash(), resultado.salt()));
        assertNotEquals("Clave123*", resultado.hash());
    }

    @Test
    void usaUnaSalDistintaParaCadaHash() {
        PasswordHasher.ResultadoHash primero = PasswordHasher.generar("Clave123*");
        PasswordHasher.ResultadoHash segundo = PasswordHasher.generar("Clave123*");

        assertNotEquals(primero.salt(), segundo.salt());
        assertNotEquals(primero.hash(), segundo.hash());
    }

    @Test
    void rechazaDatosIncompletos() {
        PasswordHasher.ResultadoHash resultado = PasswordHasher.generar("Clave123*");

        assertFalse(PasswordHasher.verificar(null, resultado.hash(), resultado.salt()));
        assertFalse(PasswordHasher.verificar("", resultado.hash(), resultado.salt()));
        assertFalse(PasswordHasher.verificar("Clave123*", null, resultado.salt()));
        assertFalse(PasswordHasher.verificar("Clave123*", resultado.hash(), "no-es-base64"));
    }
}
