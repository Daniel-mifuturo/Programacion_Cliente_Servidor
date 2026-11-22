/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package grupo8proyecto;

import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.formularios.FrmLogin;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author Dereck Sanchez
 */
/**
 * Clase principal: verifica la conexion a MySQL y abre el login.
 */
public class Principal {

    public static void main(String[] args) {
        
        if (!Conexion.probarConexion()) {
            return;
        }
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
