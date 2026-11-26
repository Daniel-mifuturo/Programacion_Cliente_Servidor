
package grupo8proyecto.formularios;

import grupo8proyecto.dao.ErroresBD;
import grupo8proyecto.dao.UsuarioDAO;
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
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Ventana de recuperación de contraseña.
 * Paso 1: se verifica el correo electrónico.
 * Paso 2: se permite ingresar y confirmar una nueva contraseña.
 */
public class FrmRecuperarContrasena extends JFrame {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final JFrame ventanaLogin;

    private final JTextField txtCorreo = new JTextField();
    private final JPasswordField txtNueva = new JPasswordField();
    private final JPasswordField txtConfirmar = new JPasswordField();

    private final JButton btnVerificar = new JButton("Verificar correo");
    private final JButton btnCambiar = new JButton("Cambiar contraseña");
    private final JButton btnVolver = new JButton("Volver al login");

    public FrmRecuperarContrasena(JFrame ventanaLogin) {
        this.ventanaLogin = ventanaLogin;

        setTitle("Recuperar contraseña - Clínica Odontológica DLM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 340);
        setLocationRelativeTo(ventanaLogin);

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        panel.add(new JLabel("Correo electrónico:"));
        panel.add(txtCorreo);
        panel.add(btnVerificar);
        panel.add(new JLabel("Nueva contraseña:"));
        JLabel lblFormato = new JLabel("Mínimo 8 caracteres, al menos un número y un símbolo.");
        lblFormato.setForeground(new java.awt.Color(40, 110, 125));
        panel.add(lblFormato);
        panel.add(txtNueva);
        panel.add(new JLabel("Confirmar contraseña:"));
        panel.add(txtConfirmar);
        panel.add(btnCambiar);
        panel.add(btnVolver);

        add(panel);
        grupo8proyecto.utilidades.EstiloBotones.aplicarRecursivo(panel);
        setSize(460, 390);
        setLocationRelativeTo(ventanaLogin);

        habilitarCambio(false);

        btnVerificar.addActionListener(e -> verificarCorreo());
        btnCambiar.addActionListener(e -> cambiarContrasena());
        btnVolver.addActionListener(e -> dispose());

        // Al cerrarse la ventana, se vuelve a mostrar el login.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (FrmRecuperarContrasena.this.ventanaLogin != null) {
                    FrmRecuperarContrasena.this.ventanaLogin.setVisible(true);
                }
            }
        });
    }

    private void habilitarCambio(boolean habilitar) {
        txtNueva.setEnabled(habilitar);
        txtConfirmar.setEnabled(habilitar);
        btnCambiar.setEnabled(habilitar);

        txtCorreo.setEnabled(!habilitar);
        btnVerificar.setEnabled(!habilitar);
    }

    private void verificarCorreo() {

        String correo = txtCorreo.getText().trim();

        if (correo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese su correo electrónico.",
                    "Campo vacío",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            JOptionPane.showMessageDialog(
                    this,
                    "El formato del correo no es válido.",
                    "Correo inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {

            if (dao.existeCorreo(correo)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Correo verificado. Ingrese su nueva contraseña.",
                        "Correo encontrado",
                        JOptionPane.INFORMATION_MESSAGE
                );

                habilitarCambio(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No existe una cuenta registrada con ese correo.",
                        "Correo no encontrado",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ErroresBD.mensaje(ex),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cambiarContrasena() {

        String nueva = new String(txtNueva.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());

        if (nueva == null || nueva.trim().isEmpty() || confirmar == null || confirmar.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Error! Contraseña no válida.",
                    "Contraseña requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nueva.length() < 8 || !nueva.matches("(?s).*\\d.*")
                || !nueva.matches("(?s).*[^\\p{Alnum}\\s].*")) {
            JOptionPane.showMessageDialog(this,
                    "La contraseña debe tener al menos 8 caracteres, incluir un número y un símbolo (por ejemplo: !, @, #, $).",
                    "Formato de contraseña inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!nueva.equals(confirmar)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Las contraseñas no coinciden.",
                    "Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {

            String correo = txtCorreo.getText().trim();

            if (dao.guardarContrasena(correo, nueva)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Contraseña actualizada correctamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No se pudo actualizar la contraseña.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ErroresBD.mensaje(ex),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
