package cl.logitrack.inventario.validation;

import cl.logitrack.inventario.model.Ubicacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de {@link UbicacionValidator} (RF-01).
 */
@DisplayName("UbicacionValidator - reglas de validacion de ubicacion")
class UbicacionValidatorTest {

    private Ubicacion ubicacionValida() {
        Ubicacion u = new Ubicacion();
        u.setCodigo("A-01-03");
        u.setDescripcion("Pasillo A, rack 01, nivel 03");
        u.setZona("Zona A");
        u.setCapacidad(100);
        return u;
    }

    @Test
    @DisplayName("Una ubicacion con datos correctos no lanza excepcion")
    void ubicacionValida_ok() {
        assertDoesNotThrow(() -> UbicacionValidator.validar(ubicacionValida()));
    }

    @Test
    @DisplayName("Rechaza codigo vacio")
    void codigoVacio() {
        Ubicacion u = ubicacionValida();
        u.setCodigo("");
        assertThrows(ValidationException.class, () -> UbicacionValidator.validar(u));
    }

    @Test
    @DisplayName("Rechaza capacidad cero o negativa")
    void capacidadInvalida() {
        Ubicacion u = ubicacionValida();
        u.setCapacidad(0);
        assertThrows(ValidationException.class, () -> UbicacionValidator.validar(u));
    }

    @Test
    @DisplayName("Rechaza codigo con formato invalido")
    void codigoFormatoInvalido() {
        Ubicacion u = ubicacionValida();
        u.setCodigo("a");
        assertThrows(ValidationException.class, () -> UbicacionValidator.validar(u));
    }
}
