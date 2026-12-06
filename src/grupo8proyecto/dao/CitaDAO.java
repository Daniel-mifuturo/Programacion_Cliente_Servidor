package grupo8proyecto.dao;

import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.modelo.Cita;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    // Consulta base: une citas con pacientes para mostrar el nombre del paciente
    private static final String SELECT_BASE
            = "SELECT c.id_cita, c.id_paciente, p.identificacion, p.nombre, "
            + "c.fecha, c.hora, c.motivo, c.estado "
            + "FROM citas c INNER JOIN pacientes p ON c.id_paciente = p.id_paciente ";

    // Abre una conexion nueva, si falla, lanza el error en vez de devolver null
    private Connection abrirConexion() throws SQLException {
        return Conexion.conectar();
}

    // Pasa cada fila del ResultSet a un objeto Cita
    private List<Cita> leerCitas(ResultSet rs) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        while (rs.next()) {
            Cita c = new Cita();
            c.setIdCita(rs.getInt("id_cita"));
            c.setIdPaciente(rs.getInt("id_paciente"));
            c.setIdentificacionPaciente(rs.getString("identificacion"));
            c.setNombrePaciente(rs.getString("nombre"));
            c.setFecha(rs.getDate("fecha").toLocalDate());
            c.setHora(rs.getTime("hora").toLocalTime());
            c.setMotivo(rs.getString("motivo"));
            c.setEstado(rs.getString("estado"));
            lista.add(c);
        }
        return lista;
    }

    // ===================== CONSULTAR =====================
    public List<Cita> listar() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY c.fecha, c.hora";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return leerCitas(rs);
        }
    }

    // Busca por parte del nombre o de la identificacion del paciente
    public List<Cita> buscarPorPaciente(String texto) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE p.nombre LIKE ? OR p.identificacion LIKE ? "
                + "ORDER BY c.fecha, c.hora";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return leerCitas(rs);
            }
        }
    }

    public List<Cita> filtrarPorFecha(LocalDate fecha) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.fecha = ? ORDER BY c.hora";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return leerCitas(rs);
            }
        }
    }

    // ============ VALIDACIONES QUE NECESITAN LA BASE ============
    // Devuelve el id del paciente con esa identificacion, o 0 si no existe
    public int buscarIdPaciente(String identificacion) throws SQLException {
        String sql = "SELECT id_paciente FROM pacientes WHERE identificacion = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_paciente");
                }
            }
        }
        return 0;
    }

    // true si ya hay una cita en esa fecha y hora.
    // idCitaActual: al modificar se manda el id de la cita, al insertar se manda 0
    public boolean horarioOcupado(LocalDate fecha, LocalTime hora, int idCitaActual) throws SQLException {
        String sql = "SELECT id_cita FROM citas WHERE fecha = ? AND hora = ? AND id_cita <> ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setTime(2, Time.valueOf(hora));
            ps.setInt(3, idCitaActual);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // true si el paciente ya tiene otra cita (no cancelada) ese mismo dia
    public boolean pacienteTieneCitaEseDia(int idPaciente, LocalDate fecha, int idCitaActual) throws SQLException {
        String sql = "SELECT id_cita FROM citas WHERE id_paciente = ? AND fecha = ? "
                + "AND estado <> 'Cancelada' AND id_cita <> ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setInt(3, idCitaActual);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ========== AGREGAR, MODIFICAR, CANCELAR, ELIMINAR ==========
    public void insertar(Cita cita) throws SQLException {
        String sql = "INSERT INTO citas (id_paciente, fecha, hora, motivo, estado) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cita.getIdPaciente());
            ps.setDate(2, Date.valueOf(cita.getFecha()));
            ps.setTime(3, Time.valueOf(cita.getHora()));
            ps.setString(4, cita.getMotivo());
            ps.setString(5, cita.getEstado());
            ps.executeUpdate();
        }
    }

    public void modificar(Cita cita) throws SQLException {
        String sql = "UPDATE citas SET id_paciente = ?, fecha = ?, hora = ?, motivo = ?, estado = ? "
                + "WHERE id_cita = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cita.getIdPaciente());
            ps.setDate(2, Date.valueOf(cita.getFecha()));
            ps.setTime(3, Time.valueOf(cita.getHora()));
            ps.setString(4, cita.getMotivo());
            ps.setString(5, cita.getEstado());
            ps.setInt(6, cita.getIdCita());
            ps.executeUpdate();
        }
    }

    public void cancelar(int idCita) throws SQLException {
        String sql = "UPDATE citas SET estado = 'Cancelada' WHERE id_cita = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontro la cita que se desea cancelar (ID " + idCita + ").");
            }
        }
    }

    public void eliminar(int idCita) throws SQLException {
        String sql = "DELETE FROM citas WHERE id_cita = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontro la cita que se desea eliminar (ID " + idCita + ").");
            }
        }
    }
}
