package grupo8proyecto.dao;

import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.modelo.BitacoraAcceso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla bitacora_accesos.
 *
 * @author Derek Salas
 */
public class BitacoraAccesoDAO {

    private Connection abrirConexion() throws SQLException {
        return Conexion.conectar();
    }

    /** Registra un intento de inicio de sesión con la fecha y hora actuales. */
    public void registrar(String correo, String resultado) throws SQLException {
        String sql = "INSERT INTO bitacora_accesos (correo, resultado, fecha_hora) VALUES (?, ?, ?)";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo.length() > 150 ? correo.substring(0, 150) : correo);
            ps.setString(2, resultado);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    /** Inserta un registro histórico importado, conservando su fecha original. */
    public void importarRegistro(BitacoraAcceso registro) throws SQLException {
        String sql = "INSERT INTO bitacora_accesos (correo, resultado, fecha_hora) VALUES (?, ?, ?)";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, registro.getCorreo());
            ps.setString(2, registro.getResultado());
            ps.setTimestamp(3, Timestamp.valueOf(registro.getFechaHora()));
            ps.executeUpdate();
        }
    }

    /**
     * Consulta la bitácora, del intento más reciente al más antiguo.
     *
     * @param correo    parte del correo a buscar, o vacío para todos
     * @param resultado EXITOSO, FALLIDO, INACTIVO, o null para todos
     */
    public List<BitacoraAcceso> consultar(String correo, String resultado) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id_bitacora, correo, resultado, fecha_hora FROM bitacora_accesos WHERE correo LIKE ?");
        if (resultado != null) {
            sql.append(" AND resultado = ?");
        }
        sql.append(" ORDER BY fecha_hora DESC, id_bitacora DESC");

        List<BitacoraAcceso> lista = new ArrayList<>();
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + (correo == null ? "" : correo.trim()) + "%");
            if (resultado != null) {
                ps.setString(2, resultado);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new BitacoraAcceso(
                            rs.getInt("id_bitacora"),
                            rs.getString("correo"),
                            rs.getString("resultado"),
                            rs.getTimestamp("fecha_hora").toLocalDateTime()));
                }
            }
        }
        return lista;
    }
}
