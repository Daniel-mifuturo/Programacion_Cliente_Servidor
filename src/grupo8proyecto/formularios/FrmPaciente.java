/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.formularios;

import grupo8proyecto.dao.PacienteDAO;
import grupo8proyecto.modelo.Paciente;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;

/**
 *
 * @author daniel
 */


public class FrmPaciente extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(FrmPaciente.class.getName());

    private final PacienteDAO pacienteDAO = new PacienteDAO();

    private JTextField txtIdentificacion;
    private JTextField txtNombre;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JTextField txtFechaNacimiento;
    private JTextField txtBuscar;

    private JTable tblPacientes;
    private DefaultTableModel modeloTabla;

    private JButton btnGuardar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private int idPacienteSeleccionado = -1;

    public FrmPaciente() {
        initComponents();

        construirInterfaz();
        configurarEventos();
        cargarPacientes();
    }

    private void construirInterfaz() {

        setTitle("Gestión de pacientes - Clínica DLM");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout(10, 10));

        JLabel lblTitulo = new JLabel(
                "CLÍNICA ODONTOLÓGICA DLM - PACIENTES",
                SwingConstants.CENTER
        );

        lblTitulo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        JPanel panelFormulario = new JPanel(new GridLayout(5, 2, 10, 10));
        panelFormulario.setBorder(
                BorderFactory.createTitledBorder("Información del paciente")
        );

        txtIdentificacion = new JTextField();
        txtNombre = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtFechaNacimiento = new JTextField();

        agregarCampo(panelFormulario, "Identificación:", txtIdentificacion);
        agregarCampo(panelFormulario, "Nombre completo:", txtNombre);
        agregarCampo(panelFormulario, "Teléfono:", txtTelefono);
        agregarCampo(panelFormulario, "Correo electrónico:", txtCorreo);
        agregarCampo(panelFormulario, "Fecha nacimiento (yyyy-MM-dd):",
                txtFechaNacimiento);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        btnGuardar = new JButton("Guardar");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        JPanel panelBusqueda = new JPanel(new BorderLayout(10, 5));
        panelBusqueda.setBorder(
                BorderFactory.createTitledBorder("Buscar pacientes")
        );

        txtBuscar = new JTextField();
        panelBusqueda.add(new JLabel("Nombre, identificación o correo:"),
                BorderLayout.WEST);
        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID", "Identificación", "Nombre",
                    "Teléfono", "Correo", "Fecha nacimiento"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPacientes = new JTable(modeloTabla);
        tblPacientes.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollTabla = new JScrollPane(tblPacientes);
        scrollTabla.setBorder(
                BorderFactory.createTitledBorder("Pacientes registrados")
        );

        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.add(panelBusqueda, BorderLayout.NORTH);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);

        getContentPane().add(panelPrincipal, BorderLayout.CENTER);

        pack();
        setSize(950, 650);
        setLocationRelativeTo(null);
    }

    private void agregarCampo(JPanel panel, String etiqueta,
            JTextField campo) {

        panel.add(new JLabel(etiqueta));
        panel.add(campo);
    }


    private void configurarEventos() {

        btnGuardar.addActionListener(e -> guardarPaciente());

        btnModificar.addActionListener(e -> modificarPaciente());

        btnEliminar.addActionListener(e -> eliminarPaciente());

        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tblPacientes.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                seleccionarPaciente();
            }
        });

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                buscarPacientes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                buscarPacientes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                buscarPacientes();
            }
        });
    }

    private void cargarPacientes() {

    btnGuardar.setEnabled(false);
    btnModificar.setEnabled(false);
    btnEliminar.setEnabled(false);

    SwingWorker<List<Paciente>, Void> worker =
            new SwingWorker<>() {

        @Override
        protected List<Paciente> doInBackground() throws Exception {

            return pacienteDAO.listarTodos();
        }

        @Override
        protected void done() {

            try {

                List<Paciente> pacientes = get();

                mostrarPacientes(pacientes);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                JOptionPane.showMessageDialog(
                        FrmPaciente.this,
                        "La operación fue interrumpida."
                );

            } catch (ExecutionException e) {

                JOptionPane.showMessageDialog(
                        FrmPaciente.this,
                        "Error al cargar pacientes: "
                        + e.getCause().getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } finally {

                btnGuardar.setEnabled(true);
                btnModificar.setEnabled(true);
                btnEliminar.setEnabled(true);
            }
        }
    };

    worker.execute();
}
    private void mostrarPacientes(List<Paciente> pacientes) {

        modeloTabla.setRowCount(0);

        for (Paciente paciente : pacientes) {

            modeloTabla.addRow(new Object[]{
                paciente.getIdPaciente(),
                paciente.getIdentificacion(),
                paciente.getNombre(),
                paciente.getTelefono(),
                paciente.getCorreo(),
                paciente.getFechaNacimiento()
            });
        }
    }


    private void buscarPacientes() {

        String criterio = txtBuscar.getText().trim();

        SwingWorker<List<Paciente>, Void> worker =
            new SwingWorker<>() {

        @Override
        protected List<Paciente> doInBackground() throws Exception {

            if (criterio.isEmpty()) {
                return pacienteDAO.listarTodos();
            }

            return pacienteDAO.buscarPorCriterio(criterio);
        }

        @Override
        protected void done() {

            try {

                mostrarPacientes(get());

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (ExecutionException e) {

                JOptionPane.showMessageDialog(
                        FrmPaciente.this,
                        "Error en la búsqueda: "
                        + e.getCause().getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

    worker.execute();
    }


    private void guardarPaciente() {

        if (!validarCampos()) {
        return;
        }

        Paciente paciente = obtenerPacienteFormulario();

        establecerBotones(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                if (pacienteDAO.existeIdentificacion(
                        paciente.getIdentificacion())) {
                    return false;
                }

                return pacienteDAO.registrar(paciente);
            }

            @Override
            protected void done() {

                try {

                    if (get()) {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Paciente registrado correctamente."
                    );

                    limpiarFormulario();
                    cargarPacientes();

                    } else {

                        JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Ya existe un paciente con esa identificación.",
                            "Identificación duplicada",
                            JOptionPane.WARNING_MESSAGE
                        );
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    JOptionPane.showMessageDialog(
                        FrmPaciente.this,
                        "Error al registrar paciente: "
                        + e.getCause().getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    establecerBotones(true);
                }
            }
        };

        worker.execute();
    }


    private void modificarPaciente() {

        if (idPacienteSeleccionado == -1) {

        JOptionPane.showMessageDialog(
                this,
                "Seleccione un paciente de la tabla."
        );

        return;
        }

        if (!validarCampos()) {
        return;
        }

        Paciente paciente = obtenerPacienteFormulario();
        paciente.setIdPaciente(idPacienteSeleccionado);

        establecerBotones(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

        @Override
        protected Boolean doInBackground() throws Exception {

            if (pacienteDAO.existeIdentificacion(
                    paciente.getIdentificacion(),
                    paciente.getIdPaciente())) {

                return false;
            }

            return pacienteDAO.modificar(paciente);
        }

        @Override
        protected void done() {

            try {

                if (get()) {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Paciente modificado correctamente."
                    );

                    limpiarFormulario();
                    cargarPacientes();

                } else {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Otro paciente ya utiliza esa identificación.",
                            "Identificación duplicada",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (ExecutionException e) {

                JOptionPane.showMessageDialog(
                        FrmPaciente.this,
                        "Error al modificar paciente: "
                        + e.getCause().getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } finally {

                establecerBotones(true);
            }
        }
    };

    worker.execute();
    }


    private void eliminarPaciente() {

        if (idPacienteSeleccionado == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Seleccione un paciente de la tabla."
            );

            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro de eliminar este paciente?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
        return;
        }

        int idEliminar = idPacienteSeleccionado;

        establecerBotones(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

        @Override
        protected Boolean doInBackground() throws Exception {

            return pacienteDAO.eliminar(idEliminar);
        }

        @Override
        protected void done() {

            try {

                if (get()) {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Paciente eliminado correctamente."
                    );

                    limpiarFormulario();
                    cargarPacientes();

                } else {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "No se encontró el paciente seleccionado."
                    );
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (ExecutionException e) {

                Throwable causa = e.getCause();

                if (causa instanceof SQLException
                        && "23000".equals(
                                ((SQLException) causa).getSQLState())) {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "No se puede eliminar este paciente porque "
                            + "tiene registros relacionados, posiblemente citas.",
                            "Registro relacionado",
                            JOptionPane.WARNING_MESSAGE
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Error al eliminar paciente: "
                            + causa.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

            } finally {

                establecerBotones(true);
            }
        }
    };

    worker.execute();
    }


    private Paciente obtenerPacienteFormulario() {

        return new Paciente(
                0,
                txtIdentificacion.getText().trim(),
                txtNombre.getText().trim(),
                txtTelefono.getText().trim(),
                txtCorreo.getText().trim(),
                txtFechaNacimiento.getText().trim()
        );
    }


    private boolean validarCampos() {

        String identificacion = txtIdentificacion.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String fecha = txtFechaNacimiento.getText().trim();

        if (identificacion.isEmpty() || nombre.isEmpty()
                || telefono.isEmpty() || correo.isEmpty()
                || fecha.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Todos los campos son obligatorios.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        if (!identificacion.matches("[a-zA-Z0-9-]{5,20}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "La identificación debe tener entre 5 y 20 caracteres "
                    + "alfanuméricos o guiones."
            );

            return false;
        }

        if (nombre.length() > 100) {

            JOptionPane.showMessageDialog(
                    this,
                    "El nombre no puede superar los 100 caracteres."
            );

            return false;
        }

        if (!telefono.matches("[0-9+() -]{8,20}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un número de teléfono válido."
            );

            return false;
        }

        if (!correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un correo electrónico válido."
            );

            return false;
        }

        if (!validarFecha(fecha)) {

            JOptionPane.showMessageDialog(
                    this,
                    "La fecha debe tener el formato yyyy-MM-dd "
                    + "y ser una fecha válida.\nEjemplo: 1995-05-20"
            );

            return false;
        }

        return true;
    }
    
    private void establecerBotones(boolean habilitados) {

    btnGuardar.setEnabled(habilitados);
    btnModificar.setEnabled(habilitados);
    btnEliminar.setEnabled(habilitados);
    btnLimpiar.setEnabled(habilitados);
    }


    private boolean validarFecha(String fecha) {

        if (!fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        SimpleDateFormat formato =
                new SimpleDateFormat("yyyy-MM-dd");

        formato.setLenient(false);

        ParsePosition posicion = new ParsePosition(0);
        Date resultado = formato.parse(fecha, posicion);

        return resultado != null
                && posicion.getIndex() == fecha.length();
    }


    private void seleccionarPaciente() {

        int fila = tblPacientes.getSelectedRow();

        if (fila == -1) {
            return;
        }

        idPacienteSeleccionado =
                Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());

        txtIdentificacion.setText(
                modeloTabla.getValueAt(fila, 1).toString()
        );

        txtNombre.setText(
                modeloTabla.getValueAt(fila, 2).toString()
        );

        txtTelefono.setText(
                modeloTabla.getValueAt(fila, 3).toString()
        );

        txtCorreo.setText(
                modeloTabla.getValueAt(fila, 4).toString()
        );

        txtFechaNacimiento.setText(
                modeloTabla.getValueAt(fila, 5).toString()
        );
    }


    private void limpiarFormulario() {

        txtIdentificacion.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtFechaNacimiento.setText("");

        idPacienteSeleccionado = -1;

        tblPacientes.clearSelection();
        txtIdentificacion.requestFocus();
    }


    private void mostrarErrorBaseDatos(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Ocurrió un error en la base de datos:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(getContentPane());

        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 756, Short.MAX_VALUE)
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 392, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>


    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(
                () -> new FrmPaciente().setVisible(true)
        );
    }

}

