/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.dao;

import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.modelo.Paciente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author daniel
 */

public class PacienteDAO {

    // 1. Consultar todos los pacientes
    public List<Paciente> listarTodos() throws SQLException {

        List<Paciente> pacientes = new ArrayList<>();

        String sql = "SELECT id_paciente, identificacion, nombre, "
                   + "telefono, correo, fecha_nacimiento "
                   + "FROM pacientes ORDER BY id_paciente";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Paciente paciente = new Paciente();

                paciente.setIdPaciente(rs.getInt("id_paciente"));
                paciente.setIdentificacion(rs.getString("identificacion"));
                paciente.setNombre(rs.getString("nombre"));
                paciente.setTelefono(rs.getString("telefono"));
                paciente.setCorreo(rs.getString("correo"));
                paciente.setFechaNacimiento(
                    rs.getString("fecha_nacimiento")
                );

                pacientes.add(paciente);
            }
        }

        return pacientes;
    }

    // 2. Buscar pacientes por nombre, identificación o correo
    public List<Paciente> buscarPorCriterio(String criterio)
            throws SQLException {

        List<Paciente> pacientes = new ArrayList<>();

        String sql = "SELECT id_paciente, identificacion, nombre, "
                   + "telefono, correo, fecha_nacimiento "
                   + "FROM pacientes "
                   + "WHERE nombre LIKE ? "
                   + "OR identificacion LIKE ? "
                   + "OR correo LIKE ? "
                   + "ORDER BY nombre";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String busqueda = "%" + criterio + "%";

            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ps.setString(3, busqueda);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Paciente paciente = new Paciente();

                    paciente.setIdPaciente(rs.getInt("id_paciente"));
                    paciente.setIdentificacion(
                        rs.getString("identificacion")
                    );
                    paciente.setNombre(rs.getString("nombre"));
                    paciente.setTelefono(rs.getString("telefono"));
                    paciente.setCorreo(rs.getString("correo"));
                    paciente.setFechaNacimiento(
                        rs.getString("fecha_nacimiento")
                    );

                    pacientes.add(paciente);
                }
            }
        }

        return pacientes;
    }

    // 3. Registrar un paciente
    public boolean registrar(Paciente paciente) throws SQLException {

        String sql = "INSERT INTO pacientes "
                   + "(identificacion, nombre, telefono, correo, "
                   + "fecha_nacimiento) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paciente.getIdentificacion());
            ps.setString(2, paciente.getNombre());
            ps.setString(3, paciente.getTelefono());
            ps.setString(4, paciente.getCorreo());
            ps.setString(5, paciente.getFechaNacimiento());

            return ps.executeUpdate() > 0;
        }
    }

    // 4. Modificar un paciente
    public boolean modificar(Paciente paciente) throws SQLException {

        String sql = "UPDATE pacientes SET "
                   + "identificacion = ?, "
                   + "nombre = ?, "
                   + "telefono = ?, "
                   + "correo = ?, "
                   + "fecha_nacimiento = ? "
                   + "WHERE id_paciente = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paciente.getIdentificacion());
            ps.setString(2, paciente.getNombre());
            ps.setString(3, paciente.getTelefono());
            ps.setString(4, paciente.getCorreo());
            ps.setString(5, paciente.getFechaNacimiento());
            ps.setInt(6, paciente.getIdPaciente());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Eliminar un paciente
    public boolean eliminar(int idPaciente) throws SQLException {

        String sql = "DELETE FROM pacientes WHERE id_paciente = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPaciente);

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Comprobar si una identificación ya existe
    public boolean existeIdentificacion(String identificacion)
            throws SQLException {

        String sql = "SELECT id_paciente FROM pacientes "
                   + "WHERE identificacion = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificacion);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 7. Comprobar identificación duplicada al modificar
    public boolean existeIdentificacion(
            String identificacion, int idPaciente)
            throws SQLException {

        String sql = "SELECT id_paciente FROM pacientes "
                   + "WHERE identificacion = ? "
                   + "AND id_paciente <> ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificacion);
            ps.setInt(2, idPaciente);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}

