package grupo8proyecto.seguridad;

/**
 * Validaciones de formato reutilizables para login, registro y administración.
 *
 * @author Derek Salas
 */
public final class Validaciones {

    private static final String REGEX_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$";
    private static final String REGEX_TELEFONO = "^[0-9]{8}$";

    private Validaciones() {
    }

    public static boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && correo.trim().matches(REGEX_CORREO);
    }

    /** Teléfono de Costa Rica: 8 dígitos, sin guiones ni espacios. */
    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && telefono.trim().matches(REGEX_TELEFONO);
    }
}
