package grupo8proyecto.dao;

import grupo8proyecto.conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a datos para la recuperación de contraseña (Módulo 3).
 * Usa la clase Conexion del grupo y las columnas reales de la tabla usuarios
 * (correo, contrasena).
 */
public class RecuperacionDAO {

    /** Devuelve true si el correo existe en la tabla usuarios. */
    public boolean existeCorreo(String correo) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE correo = ?";
        try (Connection con = Conexion.conectar()) {
            if (con == null) {
                throw new SQLException(Conexion.getUltimoError());
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, correo);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    /** Actualiza la contraseña. Devuelve true si se modificó el usuario. */
    public boolean actualizarContrasena(String correo, String nuevaContrasena) throws SQLException {
        String sql = "UPDATE usuarios SET contrasena = ? WHERE correo = ?";
        try (Connection con = Conexion.conectar()) {
            if (con == null) {
                throw new SQLException(Conexion.getUltimoError());
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nuevaContrasena);
                ps.setString(2, correo);
                return ps.executeUpdate() == 1;
            }
        }
    }
}