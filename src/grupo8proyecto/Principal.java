/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package grupo8proyecto;

import java.sql.Connection;
import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.formularios.FrmLogin;

/**
 *
 * @author daniel
 */
public class Principal {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        Connection con = Conexion.conectar();

        if(con != null){
            System.out.println("Conexión OK");
        }
        
        javax.swing.SwingUtilities.invokeLater(() ->{
            new FrmLogin().setVisible(true);
        });
    }
    
}
