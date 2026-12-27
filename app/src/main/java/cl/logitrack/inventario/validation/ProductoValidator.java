package cl.logitrack.inventario.validation;

import cl.logitrack.inventario.model.Producto;

/**
 * Validador de reglas de negocio para {@link Producto} (RF-01).
 *
 * <p>Centraliza las reglas para que puedan ser probadas de forma unitaria y
 * reutilizadas tanto por la interfaz Android como por la capa de servicios.</p>
 */
public final class ProductoValidator {

    /** Expresion regular del SKU: letras mayusculas, digitos y guion, 3 a 20 caracteres. */
    private static final String PATRON_SKU = "[A-Z0-9\\-]{3,20}";

    private ProductoValidator() {
        // Clase de utilidad: no instanciable.
    }

    /**
     * Valida un producto segun las reglas del caso.
     *
     * @param producto producto a validar.
     * @throws ValidationException si alguna regla no se cumple.
     */
    public static void validar(Producto producto) {
        if (producto == null) {
            throw new ValidationException("El producto no puede ser nulo");
        }
        validarSku(producto.getSku());
        validarNombre(producto.getNombre());
        if (producto.getStockMinimo() < 0) {
            throw new ValidationException("El stock minimo no puede ser negativo");
        }
        if (producto.getUnidadMedida() == null || producto.getUnidadMedida().trim().isEmpty()) {
            throw new ValidationException("Debe indicar la unidad de medida");
        }
    }

    private static void validarSku(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new ValidationException("El SKU es obligatorio");
        }
        if (!sku.matches(PATRON_SKU)) {
            throw new ValidationException(
                    "El SKU debe tener entre 3 y 20 caracteres (mayusculas, digitos o guion)");
        }
    }

    private static void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidationException("El nombre del producto es obligatorio");
        }
        if (nombre.trim().length() < 3) {
            throw new ValidationException("El nombre debe tener al menos 3 caracteres");
        }
    }
}
