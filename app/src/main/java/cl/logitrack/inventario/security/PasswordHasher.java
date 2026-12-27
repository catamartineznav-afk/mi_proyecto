package cl.logitrack.inventario.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilidad de resumen (hash) de contrasenas (RF-02, seguridad).
 *
 * <p>Las contrasenas no se almacenan en texto plano. Se aplica SHA-256 con una
 * sal fija de aplicacion. Para un entorno productivo real se recomendaria un
 * algoritmo con factor de costo (bcrypt / PBKDF2); para los fines academicos de
 * la Etapa 1 se usa SHA-256, suficiente para evidenciar el principio de no
 * guardar credenciales en claro y la instruccion "no compartas contrasenas
 * reales" de la actividad.</p>
 */
public final class PasswordHasher {

    private static final String ALGORITMO = "SHA-256";
    private static final String SAL_APLICACION = "LogiTrack::2026::";

    private PasswordHasher() {
    }

    /**
     * Calcula el hash hexadecimal de una contrasena.
     *
     * @param passwordPlano contrasena en texto plano (no nula).
     * @return representacion hexadecimal del hash SHA-256.
     */
    public static String hash(String passwordPlano) {
        if (passwordPlano == null) {
            throw new IllegalArgumentException("La contrasena no puede ser nula");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            byte[] bytes = digest.digest((SAL_APLICACION + passwordPlano).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 siempre esta disponible en la plataforma; no deberia ocurrir.
            throw new IllegalStateException("Algoritmo de hash no disponible: " + ALGORITMO, e);
        }
    }

    /**
     * Verifica si una contrasena en claro corresponde a un hash almacenado.
     *
     * @param passwordPlano contrasena ingresada.
     * @param hashAlmacenado hash guardado en la base de datos.
     * @return {@code true} si coinciden.
     */
    public static boolean verificar(String passwordPlano, String hashAlmacenado) {
        if (passwordPlano == null || hashAlmacenado == null) {
            return false;
        }
        return hash(passwordPlano).equals(hashAlmacenado);
    }
}
