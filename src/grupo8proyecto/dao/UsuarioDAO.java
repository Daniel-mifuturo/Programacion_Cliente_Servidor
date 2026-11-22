/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.dao;
import grupo8proyecto.modelo.Usuario;
import grupo8proyecto.conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author daniel
 */
public class UsuarioDAO {

    public boolean validarUsuario(String usuario, String password) {
        String sql
                = "SELECT * FROM usuarios "
                + "WHERE correo=? AND contrasena=?";

        try (
                Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public boolean existeCorreo(String correo) {
        String sql = "SELECT id FROM usuarios WHERE correo=?";

        try (
                Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public boolean registrarUsuario(String nombre, String telefono, String adicional,
            String correo, String contrasena) {
        String sql = "INSERT INTO usuarios (nombre_completo, telefono, dato_adicional, correo, contrasena) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, telefono);
            ps.setString(3, adicional);
            ps.setString(4, correo);
            ps.setString(5, contrasena);

            ps.executeUpdate();

            return true;

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return false;
    }
    public Usuario autenticarUsuario(String correo, String password) {

    String sql = "SELECT id, nombre_completo, correo, contrasena, rol "
               + "FROM usuarios WHERE correo = ? AND contrasena = ?";

    try (
        Connection con = Conexion.conectar();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setString(1, correo);
        ps.setString(2, password);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                Usuario usuario = new Usuario(
                    rs.getInt("id"),
                    rs.getString("nombre_completo"),
                    rs.getString("correo"),
                    rs.getString("contrasena"),
                    rs.getString("rol")
                );

                return usuario;
            }
        }

    } catch (Exception e) {
        System.out.println("Error al autenticar: " + e.getMessage());
    }

    return null;
}

}