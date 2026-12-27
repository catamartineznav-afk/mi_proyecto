package cl.logitrack.inventario.validation;

import cl.logitrack.inventario.model.Producto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de {@link ProductoValidator} (RF-01).
 */
@DisplayName("ProductoValidator - reglas de validacion de producto")
class ProductoValidatorTest {

    private Producto productoValido() {
        Producto p = new Producto();
        p.setSku("PROD-001");
        p.setNombre("Caja plastica 60L");
        p.setUnidadMedida("UN");
        p.setStockMinimo(5);
        return p;
    }

    @Test
    @DisplayName("Un producto con datos correctos no lanza excepcion")
    void productoValido_ok() {
        assertDoesNotThrow(() -> ProductoValidator.validar(productoValido()));
    }

    @Test
    @DisplayName("Rechaza SKU vacio")
    void skuVacio() {
        Producto p = productoValido();
        p.setSku("  ");
        assertThrows(ValidationException.class, () -> ProductoValidator.validar(p));
    }

    @Test
    @DisplayName("Rechaza SKU con formato invalido (minusculas/espacios)")
    void skuFormatoInvalido() {
        Producto p = productoValido();
        p.setSku("prod 001");
        assertThrows(ValidationException.class, () -> ProductoValidator.validar(p));
    }

    @Test
    @DisplayName("Rechaza nombre demasiado corto")
    void nombreCorto() {
        Producto p = productoValido();
        p.setNombre("AB");
        assertThrows(ValidationException.class, () -> ProductoValidator.validar(p));
    }

    @Test
    @DisplayName("Rechaza stock minimo negativo")
    void stockNegativo() {
        Producto p = productoValido();
        p.setStockMinimo(-1);
        assertThrows(ValidationException.class, () -> ProductoValidator.validar(p));
    }

    @Test
    @DisplayName("Rechaza producto nulo")
    void productoNulo() {
        assertThrows(ValidationException.class, () -> ProductoValidator.validar(null));
    }
}
