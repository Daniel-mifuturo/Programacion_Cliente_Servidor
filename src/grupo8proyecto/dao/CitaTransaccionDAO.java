package grupo8proyecto.dao;

import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.modelo.Cita;
import grupo8proyecto.modelo.Paciente;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;

public class CitaTransaccionDAO {

    private static final String SQL_INSERTAR_PACIENTE
            = "INSERT INTO pacientes (identificacion, nombre, telefono, correo, fecha_nacimiento) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_INSERTAR_CITA
            = "INSERT INTO citas (id_paciente, fecha, hora, motivo, estado) "
            + "VALUES (?, ?, ?, ?, ?)";

    // Abre una conexión nueva (si falla, Conexion ya lanza la SQLException)
    private Connection abrirConexion() throws SQLException {
        return Conexion.conectar();
    }

    public int registrarPacienteConCita(Paciente paciente, Cita cita) throws SQLException {
        try (Connection con = abrirConexion()) {

            con.setAutoCommit(false); // inicia la transacción

            try {
                // 1. Insertar el paciente y pedir el id que genera MySQL
                int idPaciente = 0;
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_PACIENTE,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, paciente.getIdentificacion());
                    ps.setString(2, paciente.getNombre());
                    ps.setString(3, paciente.getTelefono());
                    ps.setString(4, paciente.getCorreo());
                    ps.setDate(5, Date.valueOf(paciente.getFechaNacimiento()));
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            idPaciente = rs.getInt(1);
                        }
                    }
                }

                if (idPaciente == 0) {
                    throw new SQLException("No se pudo obtener el id del paciente nuevo.");
                }

                // 2. Insertar la primera cita usando el id del paciente
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_CITA)) {
                    ps.setInt(1, idPaciente);
                    ps.setDate(2, Date.valueOf(cita.getFecha()));
                    ps.setTime(3, Time.valueOf(cita.getHora()));
                    ps.setString(4, cita.getMotivo());
                    ps.setString(5, cita.getEstado());
                    ps.executeUpdate();
                }

                // 3. Si llego hasta aquí, todo salio bien: se guardan las dos cosas
                con.commit();
                return idPaciente;

            } catch (SQLException | RuntimeException ex) {
                // 4. Algo fallo: se deshace TODO, incluido el paciente ya insertado.
                // Tambien se revierte ante errores inesperados de conversion o ejecucion.
                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;

            } finally {
                // 5. Se restaura el modo de confirmacion antes de devolver la conexion.
                // try-with-resources cerrara la conexion incluso si esta restauracion falla.
                con.setAutoCommit(true);
            }
        }
    }
}
