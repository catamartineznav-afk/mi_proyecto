package cl.logitrack.inventario.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link PasswordHasher} (RF-02, seguridad).
 */
@DisplayName("PasswordHasher - resumen seguro de contrasenas")
class PasswordHasherTest {

    @Test
    @DisplayName("El hash no coincide con la contrasena en texto plano")
    void hashNoEsTextoPlano() {
        String password = "Clave2026";
        String hash = PasswordHasher.hash(password);
        assertNotEquals(password, hash, "El hash no debe ser igual a la contrasena");
        assertEquals(64, hash.length(), "SHA-256 produce 64 caracteres hexadecimales");
    }

    @Test
    @DisplayName("La misma contrasena produce siempre el mismo hash (determinista)")
    void hashEsDeterminista() {
        assertEquals(PasswordHasher.hash("abc123"), PasswordHasher.hash("abc123"));
    }

    @Test
    @DisplayName("Contrasenas distintas producen hashes distintos")
    void hashesDistintos() {
        assertNotEquals(PasswordHasher.hash("abc123"), PasswordHasher.hash("abc124"));
    }

    @Test
    @DisplayName("verificar() acepta la contrasena correcta")
    void verificarCorrecta() {
        String hash = PasswordHasher.hash("Secreto123");
        assertTrue(PasswordHasher.verificar("Secreto123", hash));
    }

    @Test
    @DisplayName("verificar() rechaza una contrasena incorrecta")
    void verificarIncorrecta() {
        String hash = PasswordHasher.hash("Secreto123");
        assertFalse(PasswordHasher.verificar("otraClave", hash));
    }

    @Test
    @DisplayName("hash() rechaza entrada nula")
    void hashNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
