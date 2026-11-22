package grupo8proyecto.excepciones;

/**
 * Se lanza cuando la contraseña es correcta pero el administrador
 * desactivó la cuenta.
 *
 * @author Derek Salas
 */
public class UsuarioInactivoException extends Exception {

    public UsuarioInactivoException(String correo) {
        super("La cuenta " + correo + " está desactivada. Contacte al administrador.");
    }
}
