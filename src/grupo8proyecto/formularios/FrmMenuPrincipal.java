package grupo8proyecto.formularios;

import grupo8proyecto.modelo.Usuario;
import grupo8proyecto.seguridad.Sesion;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Ventana principal que se abre después de un inicio de sesión correcto.
 *
 * VERSIÓN BÁSICA hecha para conectar el login (Módulo 3). El diseño final de
 * esta ventana y el acceso a pacientes le corresponden a Daniel (Integrante 1),
 * que puede reemplazarla manteniendo el constructor FrmMenuPrincipal(Usuario).
 *
 * Las opciones administrativas solo se muestran al rol ADMINISTRADOR.
 *
 * @author Derek Salas
 */
public class FrmMenuPrincipal extends JFrame {

    private final Usuario usuario;

    public FrmMenuPrincipal(Usuario usuario) {
        this.usuario = usuario;

        setTitle("Menú principal - Clínica Odontológica DLM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JLabel lblClinica = new JLabel("CLÍNICA ODONTOLÓGICA DLM", SwingConstants.CENTER);
        lblClinica.setFont(lblClinica.getFont().deriveFont(Font.BOLD, 18f));
        JLabel lblUsuario = new JLabel("Usuario: " + usuario.getNombreCompleto(), SwingConstants.CENTER);
        JLabel lblRol = new JLabel("Rol: " + usuario.getRol(), SwingConstants.CENTER);

        JPanel encabezado = new JPanel(new GridLayout(0, 1, 4, 4));
        encabezado.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        encabezado.add(lblClinica);
        encabezado.add(lblUsuario);
        encabezado.add(lblRol);

        JButton btnPacientes = new JButton("Pacientes");
        JButton btnCitas = new JButton("Citas");
        JButton btnUsuarios = new JButton("Administración de usuarios");
        JButton btnBitacora = new JButton("Bitácora de accesos");
        JButton btnCerrarSesion = new JButton("Cerrar sesión");

        JPanel opciones = new JPanel(new GridLayout(0, 1, 8, 8));
        opciones.setBorder(BorderFactory.createEmptyBorder(10, 60, 10, 60));
        opciones.add(btnPacientes);
        opciones.add(btnCitas);
        // Restricción por rol: un USUARIO normal no ve las opciones administrativas
        if (usuario.esAdministrador()) {
            opciones.add(btnUsuarios);
            opciones.add(btnBitacora);
        }

        JPanel pie = new JPanel();
        pie.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        pie.add(btnCerrarSesion);

        add(encabezado, BorderLayout.NORTH);
        // Los botones mantienen su alto normal aunque haya menos opciones
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(opciones, BorderLayout.NORTH);
        add(contenedor, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setLocationRelativeTo(null);

        btnPacientes.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "El módulo de pacientes se integrará cuando esté listo FrmPacientes.",
                "Pacientes", JOptionPane.INFORMATION_MESSAGE));
        btnCitas.addActionListener(e -> new FrmCitas().setVisible(true));
        btnUsuarios.addActionListener(e -> new FrmAdministracionUsuarios(usuario).setVisible(true));
        btnBitacora.addActionListener(e -> new FrmBitacora(usuario).setVisible(true));
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
    }

    public Usuario getUsuario() {
        return usuario;
    }

    private void cerrarSesion() {
        int r = JOptionPane.showConfirmDialog(this, "¿Desea cerrar la sesión?", "Cerrar sesión",
                JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            Sesion.cerrar();
            // Cierra también las ventanas abiertas desde el menú (citas, usuarios, bitácora)
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                if (w != this) {
                    w.dispose();
                }
            }
            new FrmLogin().setVisible(true);
            dispose();
        }
    }
}
