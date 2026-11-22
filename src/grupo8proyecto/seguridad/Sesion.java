package grupo8proyecto.seguridad;

import grupo8proyecto.modelo.Usuario;

/**
 * Guarda el usuario que inició sesión, para que cualquier ventana
 * (por ejemplo FrmMenuPrincipal) pueda consultar su nombre y su rol.
 *
 * @author Derek Salas
 */
public final class Sesion {

    private static Usuario usuarioActual;

    private Sesion() {
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static void cerrar() {
        usuarioActual = null;
    }

    public static boolean esAdministrador() {
        return usuarioActual != null && usuarioActual.esAdministrador();
    }
}
