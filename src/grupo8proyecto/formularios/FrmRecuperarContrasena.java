package grupo8proyecto.formularios;

import grupo8proyecto.dao.ErroresBD;
import grupo8proyecto.dao.UsuarioDAO;
import grupo8proyecto.seguridad.Validaciones;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Recuperación de contraseña (Módulo 3).
 *
 * Proceso:
 * 1. Se solicita el correo y se valida el formato.
 * 2. Se consulta si existe en MySQL.
 * 3. Se genera una contraseña temporal aleatoria.
 * 4. Se guarda con SHA-256 + salt nuevo (UsuarioDAO.restablecerContrasena).
 * 5. Se informa el resultado.
 *
 * LIMITACIÓN DOCUMENTADA: el proyecto no tiene servicio de correo, por eso la
 * contraseña temporal se muestra en pantalla para la demostración. En ningún
 * momento se dice que se envió un correo.
 *
 * Los listeners se registran una sola vez en el constructor (antes se
 * necesitaban dos clics porque el listener se agregaba dentro del evento).
 *
 * @author Derek Salas
 */
public class FrmRecuperarContrasena extends JFrame {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final JFrame ventanaLogin;

    private final JTextField txtCorreo = new JTextField();
    private final JButton btnGenerar = new JButton("Generar contraseña temporal");
    private final JButton btnVolver = new JButton("Volver al login");

    public FrmRecuperarContrasena(JFrame ventanaLogin) {
        this.ventanaLogin = ventanaLogin;

        setTitle("Recuperar contraseña - Clínica Odontológica DLM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(440, 250);
        setResizable(false);
        setLocationRelativeTo(ventanaLogin);

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        panel.add(new JLabel("Correo electrónico registrado:"));
        panel.add(txtCorreo);
        panel.add(btnGenerar);
        panel.add(btnVolver);

        JLabel nota = new JLabel("<html><i>Nota: el sistema no envía correos; la contraseña temporal "
                + "se muestra en pantalla.</i></html>");
        nota.setBorder(BorderFactory.createEmptyBorder(0, 25, 10, 25));

        add(panel, BorderLayout.CENTER);
        add(nota, BorderLayout.SOUTH);

        // Cada listener se registra una sola vez
        btnGenerar.addActionListener(e -> recuperar());
        txtCorreo.addActionListener(e -> recuperar());
        btnVolver.addActionListener(e -> dispose());

        // Al cerrarse por cualquier vía, se vuelve a mostrar el login
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (FrmRecuperarContrasena.this.ventanaLogin != null) {
                    FrmRecuperarContrasena.this.ventanaLogin.setVisible(true);
                }
            }
        });
    }

    private void recuperar() {
        String correo = txtCorreo.getText().trim();

        if (correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese su correo electrónico.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validaciones.esCorreoValido(correo)) {
            JOptionPane.showMessageDialog(this, "El formato del correo no es válido.",
                    "Correo inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!dao.existeCorreo(correo)) {
                JOptionPane.showMessageDialog(this,
                        "No existe una cuenta registrada con ese correo.",
                        "Correo no encontrado", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int respuesta = JOptionPane.showConfirmDialog(this,
                    "Se reemplazará la contraseña actual de " + correo
                    + " por una contraseña temporal.\n¿Desea continuar?",
                    "Confirmar recuperación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }

            String temporal = dao.restablecerContrasena(correo);
            if (temporal == null) {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar la contraseña.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            mostrarContrasenaTemporal(temporal);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ErroresBD.mensaje(ex),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Muestra la contraseña en un campo de solo lectura para poder copiarla. */
    private void mostrarContrasenaTemporal(String temporal) {
        JTextField campo = new JTextField(temporal);
        campo.setEditable(false);
        campo.setFont(campo.getFont().deriveFont(16f));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("<html>La contraseña se actualizó en la base de datos.<br>"
                + "Su contraseña temporal es:</html>"), BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        panel.add(new JLabel("<html><i>Por limitación del prototipo no se envía correo.<br>"
                + "Use esta contraseña para iniciar sesión.</i></html>"), BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "Contraseña temporal generada",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
