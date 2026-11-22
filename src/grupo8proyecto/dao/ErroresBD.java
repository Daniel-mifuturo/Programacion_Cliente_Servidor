package grupo8proyecto.dao;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Traduce los SQLException a mensajes que el usuario pueda entender.
 *
 * @author Derek Salas
 */
public final class ErroresBD {

    private ErroresBD() {
    }

    public static String mensaje(SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException || e.getErrorCode() == 1062) {
            return "Ya existe un registro con ese dato (por ejemplo, el correo ya está registrado).";
        }
        String estado = e.getSQLState();
        if (estado != null && estado.startsWith("08")) {
            return "No se pudo conectar con la base de datos. Verifique que MySQL esté encendido "
                    + "y que config.properties tenga los datos correctos.";
        }
        if (e.getErrorCode() == 1146 || e.getErrorCode() == 1054) {
            return "La base de datos no tiene la estructura esperada. Ejecute los scripts de la carpeta sql.\n"
                    + "Detalle: " + e.getMessage();
        }
        if (e.getMessage() != null && e.getMessage().startsWith("No se pudo")) {
            // Mensaje que ya viene armado desde Conexion.getUltimoError()
            return e.getMessage();
        }
        return "Ocurrió un error en la base de datos: " + e.getMessage();
    }
}
