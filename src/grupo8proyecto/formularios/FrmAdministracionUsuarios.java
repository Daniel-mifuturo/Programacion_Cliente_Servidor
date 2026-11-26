package grupo8proyecto.formularios;

import grupo8proyecto.dao.ErroresBD;
import grupo8proyecto.dao.UsuarioDAO;
import grupo8proyecto.modelo.Usuario;
import grupo8proyecto.seguridad.Validaciones;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Administración de usuarios (solo ADMINISTRADOR).
 *
 * Permite listar, buscar por nombre o correo, modificar datos, cambiar el rol
 * y activar o desactivar usuarios. La tabla nunca muestra contraseñas,
 * hashes ni salts.
 *
 * @author Derek Salas
 */
public class FrmAdministracionUsuarios extends JFrame {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final UsuarioDAO dao = new UsuarioDAO();
    private final Usuario usuarioActual;
    private List<Usuario> usuariosMostrados = List.of();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Teléfono", "Correo", "Rol", "Estado", "Fecha de registro"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    private final JTextField txtBuscar = new JTextField(20);
    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtAdicional = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JComboBox<String> cmbRol = new JComboBox<>(
            new String[]{Usuario.ROL_USUARIO, Usuario.ROL_ADMINISTRADOR});
    private final JCheckBox chkActivo = new JCheckBox("Activo");
    private final JButton btnGuardar = new JButton("Guardar cambios");
    private final JButton btnEstado = new JButton("Activar / Desactivar");
    private final JLabel lblEstado = new JLabel(" ");

    public FrmAdministracionUsuarios(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;

        setTitle("Administración de usuarios - Clínica Odontológica DLM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        configurarMenuArchivo();
        add(crearPanelBusqueda(), BorderLayout.NORTH);
        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelFormulario(), BorderLayout.SOUTH);

        habilitarFormulario(false);
        if (tienePermiso()) {
            cargarUsuarios(null);
        }
    }

    /** Solo un administrador activo puede usar esta ventana. */
    private boolean tienePermiso() {
        return usuarioActual != null && usuarioActual.esAdministrador();
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible && !tienePermiso()) {
            JOptionPane.showMessageDialog(null,
                    "No tiene permisos para administrar usuarios. Esta opción es solo para administradores.",
                    "Acceso restringido", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        super.setVisible(visible);
    }

    // ===================== CONSTRUCCIÓN DE LA VENTANA =====================

    private void configurarMenuArchivo() {
        JMenuBar barra=new JMenuBar(); JMenu archivo=new JMenu("Archivo"); JMenuItem salir=new JMenuItem("Salir");
        salir.addActionListener(e->dispose()); archivo.add(salir); barra.add(archivo); setJMenuBar(barra);
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Buscar por nombre o correo"));
        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Mostrar todos");
        panel.add(txtBuscar);
        panel.add(btnBuscar);
        panel.add(btnTodos);
        panel.add(lblEstado);

        btnBuscar.addActionListener(e -> cargarUsuarios(txtBuscar.getText().trim()));
        txtBuscar.addActionListener(e -> cargarUsuarios(txtBuscar.getText().trim()));
        btnTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cargarUsuarios(null);
        });
        return panel;
    }

    private JScrollPane crearPanelTabla() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccionado();
            }
        });
        return new JScrollPane(tabla);
    }

    private JPanel crearPanelFormulario() {
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createTitledBorder("Datos del usuario seleccionado"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        txtId.setEditable(false);
        agregarCampo(campos, c, 0, 0, "ID:", txtId);
        agregarCampo(campos, c, 0, 1, "Nombre completo:", txtNombre);
        agregarCampo(campos, c, 0, 2, "Teléfono:", txtTelefono);
        agregarCampo(campos, c, 2, 0, "Correo:", txtCorreo);
        agregarCampo(campos, c, 2, 1, "Dato adicional:", txtAdicional);
        agregarCampo(campos, c, 2, 2, "Rol:", cmbRol);
        c.gridx = 3;
        c.gridy = 3;
        campos.add(chkActivo, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLimpiar = new JButton("Limpiar selección");
        JButton btnCerrar = new JButton("Salir");
        botones.add(btnGuardar);
        botones.add(btnEstado);
        botones.add(btnLimpiar);
        botones.add(btnCerrar);

        btnGuardar.addActionListener(e -> guardarCambios());
        btnEstado.addActionListener(e -> alternarEstado());
        btnLimpiar.addActionListener(e -> tabla.clearSelection());
        btnCerrar.addActionListener(e -> dispose());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(campos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints c, int x, int y, String etiqueta,
            java.awt.Component campo) {
        c.gridx = x;
        c.gridy = y;
        c.weightx = 0;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = x + 1;
        c.weightx = 1;
        panel.add(campo, c);
    }

    // ===================== CARGA DE DATOS =====================

    /** Carga los usuarios en segundo plano para no congelar la ventana. */
    private void cargarUsuarios(String filtro) {
        lblEstado.setText("Cargando usuarios...");
        new SwingWorker<List<Usuario>, Void>() {
            @Override
            protected List<Usuario> doInBackground() throws Exception {
                return (filtro == null || filtro.isEmpty()) ? dao.listar() : dao.buscar(filtro);
            }

            @Override
            protected void done() {
                try {
                    llenarTabla(get());
                } catch (ExecutionException ex) {
                    lblEstado.setText(" ");
                    mostrarError(ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void llenarTabla(List<Usuario> usuarios) {
        usuariosMostrados = usuarios;
        modelo.setRowCount(0);
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{
                u.getId(),
                u.getNombreCompleto(),
                u.getTelefono(),
                u.getCorreo(),
                u.getRol(),
                u.isActivo() ? "Activo" : "Inactivo",
                u.getFechaRegistro() == null ? "" : u.getFechaRegistro().format(FORMATO_FECHA)
            });
        }
        lblEstado.setText(usuarios.size() + " usuario(s)");
        limpiarFormulario();
    }

    private Usuario getSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return usuariosMostrados.get(tabla.convertRowIndexToModel(fila));
    }

    private void mostrarSeleccionado() {
        Usuario u = getSeleccionado();
        if (u == null) {
            limpiarFormulario();
            return;
        }
        txtId.setText(String.valueOf(u.getId()));
        txtNombre.setText(u.getNombreCompleto());
        txtTelefono.setText(u.getTelefono());
        txtAdicional.setText(u.getDatoAdicional() == null ? "" : u.getDatoAdicional());
        txtCorreo.setText(u.getCorreo());
        cmbRol.setSelectedItem(u.getRol());
        chkActivo.setSelected(u.isActivo());
        btnEstado.setText(u.isActivo() ? "Desactivar" : "Activar");
        habilitarFormulario(true);
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtAdicional.setText("");
        txtCorreo.setText("");
        cmbRol.setSelectedIndex(0);
        chkActivo.setSelected(false);
        btnEstado.setText("Activar / Desactivar");
        habilitarFormulario(false);
    }

    private void habilitarFormulario(boolean habilitar) {
        txtNombre.setEnabled(habilitar);
        txtTelefono.setEnabled(habilitar);
        txtAdicional.setEnabled(habilitar);
        txtCorreo.setEnabled(habilitar);
        cmbRol.setEnabled(habilitar);
        chkActivo.setEnabled(habilitar);
        btnGuardar.setEnabled(habilitar);
        btnEstado.setEnabled(habilitar);
    }

    // ===================== OPERACIONES =====================

    private void guardarCambios() {
        Usuario original = getSeleccionado();
        if (original == null) {
            return;
        }
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String rol = (String) cmbRol.getSelectedItem();
        boolean activo = chkActivo.isSelected();

        if (Validaciones.esVacio(nombre) || Validaciones.esVacio(telefono) || Validaciones.esVacio(correo)) {
            advertir("Nombre, teléfono y correo son obligatorios.");
            return;
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            advertir("El teléfono debe tener 8 dígitos, sin guiones ni espacios.");
            return;
        }
        if (!Validaciones.esCorreoValido(correo)) {
            advertir("El formato del correo no es válido.");
            return;
        }

        try {
            if (dao.existeCorreoEnOtroUsuario(correo, original.getId())) {
                advertir("Ese correo ya pertenece a otro usuario.");
                return;
            }
            boolean dejaDeSerAdminActivo = original.esAdministrador() && original.isActivo()
                    && (!Usuario.ROL_ADMINISTRADOR.equals(rol) || !activo);
            if (!validarCambioDeAdministrador(original, dejaDeSerAdminActivo)) {
                return;
            }

            int r = JOptionPane.showConfirmDialog(this, "¿Guardar los cambios de " + original.getNombreCompleto() + "?",
                    "Confirmar cambios", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }

            Usuario editado = new Usuario(original.getId(), nombre, telefono, txtAdicional.getText().trim(),
                    correo, rol, activo, original.getFechaRegistro());
            if (dao.actualizar(editado)) {
                JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                advertir("El usuario ya no existe. Se recargará la lista.");
            }
            cargarUsuarios(txtBuscar.getText().trim());
        } catch (SQLException ex) {
            mostrarError(ex);
        }
    }

    private void alternarEstado() {
        Usuario u = getSeleccionado();
        if (u == null) {
            return;
        }
        boolean nuevoEstado = !u.isActivo();
        try {
            if (!validarCambioDeAdministrador(u, !nuevoEstado && u.esAdministrador())) {
                return;
            }
            String accion = nuevoEstado ? "activar" : "desactivar";
            int r = JOptionPane.showConfirmDialog(this, "¿Desea " + accion + " al usuario " + u.getNombreCompleto() + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
            dao.cambiarEstado(u.getId(), nuevoEstado);
            JOptionPane.showMessageDialog(this, "Usuario " + (nuevoEstado ? "activado." : "desactivado."),
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarUsuarios(txtBuscar.getText().trim());
        } catch (SQLException ex) {
            mostrarError(ex);
        }
    }

    /**
     * Evita que el administrador se quite sus propios permisos y que el
     * sistema se quede sin ningún administrador activo.
     */
    private boolean validarCambioDeAdministrador(Usuario u, boolean pierdePermisos) throws SQLException {
        if (!pierdePermisos) {
            return true;
        }
        if (u.getId() == usuarioActual.getId()) {
            advertir("No puede quitarse el rol de administrador ni desactivar su propia cuenta.");
            return false;
        }
        if (dao.contarAdministradoresActivos() <= 1) {
            advertir("Debe existir al menos un administrador activo en el sistema.");
            return false;
        }
        return true;
    }

    private void advertir(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(Throwable ex) {
        String mensaje = ex instanceof SQLException sql ? ErroresBD.mensaje(sql) : String.valueOf(ex.getMessage());
        JOptionPane.showMessageDialog(this, mensaje, "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
