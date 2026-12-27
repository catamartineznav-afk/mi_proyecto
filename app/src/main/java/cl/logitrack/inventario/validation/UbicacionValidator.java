package cl.logitrack.inventario.validation;

import cl.logitrack.inventario.model.Ubicacion;

/**
 * Validador de reglas de negocio para {@link Ubicacion} (RF-01).
 */
public final class UbicacionValidator {

    private static final String PATRON_CODIGO = "[A-Z0-9\\-]{2,15}";

    private UbicacionValidator() {
    }

    /**
     * Valida una ubicacion de almacenamiento.
     *
     * @param ubicacion ubicacion a validar.
     * @throws ValidationException si alguna regla no se cumple.
     */
    public static void validar(Ubicacion ubicacion) {
        if (ubicacion == null) {
            throw new ValidationException("La ubicacion no puede ser nula");
        }
        if (ubicacion.getCodigo() == null || ubicacion.getCodigo().trim().isEmpty()) {
            throw new ValidationException("El codigo de ubicacion es obligatorio");
        }
        if (!ubicacion.getCodigo().matches(PATRON_CODIGO)) {
            throw new ValidationException(
                    "El codigo debe tener entre 2 y 15 caracteres (mayusculas, digitos o guion)");
        }
        if (ubicacion.getCapacidad() <= 0) {
            throw new ValidationException("La capacidad debe ser mayor que cero");
        }
    }
}
