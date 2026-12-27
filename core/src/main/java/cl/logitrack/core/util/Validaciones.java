package cl.logitrack.core.util;

import cl.logitrack.core.exception.ValidationException;

/**
 * Reglas de validación reutilizables por los servicios. Centralizar la
 * validación evita duplicación y facilita las pruebas unitarias.
 */
public final class Validaciones {

    private Validaciones() { }

    /** Exige que un texto no sea nulo ni vacío. */
    public static void requiereTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidationException("El campo '" + campo + "' es obligatorio.");
        }
    }

    /** Exige que un texto no supere un largo máximo. */
    public static void largoMaximo(String valor, int max, String campo) {
        if (valor != null && valor.length() > max) {
            throw new ValidationException(
                "El campo '" + campo + "' supera el largo máximo de " + max + " caracteres.");
        }
    }

    /** Exige que un entero no sea negativo (validación de límite). */
    public static void noNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new ValidationException("El campo '" + campo + "' no puede ser negativo.");
        }
    }

    /** Exige un largo mínimo (p.ej. contraseñas). */
    public static void largoMinimo(String valor, int min, String campo) {
        if (valor == null || valor.length() < min) {
            throw new ValidationException(
                "El campo '" + campo + "' debe tener al menos " + min + " caracteres.");
        }
    }
}
