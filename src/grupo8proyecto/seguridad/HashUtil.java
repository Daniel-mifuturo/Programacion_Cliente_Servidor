package grupo8proyecto.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Utilidades de seguridad para contraseñas (Módulo 3).
 *
 * Las contraseñas se guardan como SHA-256(salt + contraseña) en hexadecimal.
 * Cada usuario tiene su propio salt aleatorio, guardado en la columna "salt".
 * Este formato es el mismo que produce MySQL con SHA2(CONCAT(salt, clave), 256),
 * por eso el script SQL puede crear usuarios de prueba ya cifrados.
 *
 * @author Derek Salas
 */
public final class HashUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CARACTERES_TEMPORALES
            = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    private HashUtil() {
    }

    /** Genera un salt aleatorio de 16 bytes, en hexadecimal (32 caracteres). */
    public static String generarSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return aHex(bytes);
    }

    /** Calcula SHA-256(salt + contraseña) y lo devuelve en hexadecimal. */
    public static String hashear(String contrasena, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((salt + contrasena).getBytes(StandardCharsets.UTF_8));
            return aHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 siempre existe en Java, esto no deberia pasar
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /** Compara una contraseña escrita con el hash y salt guardados. */
    public static boolean verificar(String contrasena, String salt, String hashGuardado) {
        if (salt == null || hashGuardado == null) {
            return false;
        }
        byte[] a = hashear(contrasena, salt).getBytes(StandardCharsets.UTF_8);
        byte[] b = hashGuardado.toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    /** Genera una contraseña temporal legible (sin 0/O, 1/l/I para evitar confusiones). */
    public static String generarContrasenaTemporal(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(CARACTERES_TEMPORALES.charAt(RANDOM.nextInt(CARACTERES_TEMPORALES.length())));
        }
        return sb.toString();
    }

    private static String aHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
