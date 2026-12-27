package cl.logitrack.core.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Genera y verifica hashes SHA-256 (en hexadecimal) de contraseñas.
 * <p>
 * No se almacenan contraseñas en claro: la base de datos solo guarda el hash.
 * Para un entorno productivo real se recomienda un algoritmo con sal y costo
 * (bcrypt/Argon2); SHA-256 se usa aquí por simplicidad del prototipo
 * académico y para no depender de librerías externas en el emulador.
 */
public final class PasswordHasher {

    private PasswordHasher() { }

    /** Devuelve el hash SHA-256 en hexadecimal de la contraseña. */
    public static String hash(String passwordPlano) {
        if (passwordPlano == null) {
            throw new IllegalArgumentException("La contraseña no puede ser nula.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(passwordPlano.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }

    /** Verifica una contraseña en claro contra un hash almacenado. */
    public static boolean verificar(String passwordPlano, String hashAlmacenado) {
        if (passwordPlano == null || hashAlmacenado == null) {
            return false;
        }
        return hash(passwordPlano).equalsIgnoreCase(hashAlmacenado);
    }
}
