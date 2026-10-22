/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.dao;
import grupo8proyecto.conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author daniel
 */
public class UsuarioDAO {
    
    public boolean validarUsuario (String usuario, String password) {
        String sql =
            "SELECT * FROM usuarios " +
            "WHERE usuario=? AND password=?";

        try (
            Connection con = Conexion.conectar();
            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            ps.setString(1, usuario);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return false;
    }
    
    
}
    

