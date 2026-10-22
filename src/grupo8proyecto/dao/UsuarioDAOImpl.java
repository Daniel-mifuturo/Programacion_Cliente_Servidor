/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.dao;

import javax.swing.JOptionPane;

/**
 *
 * @author daniel
 */
public class UsuarioDAOImpl implements UsuarioDAOInterf{

    @Override
    public void Passwordreset (String correo) {
    JOptionPane.showMessageDialog(null,"Solicitud de reset de contraseña enviado al usuario: " + correo);
        
    }
    
    
    
}
