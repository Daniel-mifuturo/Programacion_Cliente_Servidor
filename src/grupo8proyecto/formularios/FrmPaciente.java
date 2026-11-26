/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.formularios;

import grupo8proyecto.dao.PacienteDAO;
import grupo8proyecto.modelo.Usuario;
import grupo8proyecto.modelo.Paciente;
import grupo8proyecto.utilidades.ExportadorCSV;
import grupo8proyecto.utilidades.ImportadorCSV;
import grupo8proyecto.utilidades.TransferenciaDAT;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.sql.SQLException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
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
    private Usuario usuarioActual;

    public FrmPaciente() { this(null); }

    public FrmPaciente(Usuario usuario) {
        this.usuarioActual = usuario;
        initComponents();
        construirInterfaz();
        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        configurarMenuImportacionExportacion();
        configurarEventos();
        cargarPacientes();
    }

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
    private JButton btnExportar;

    // Barra de estado: informa al usuario cuando hay una tarea en segundo plano.
    private JLabel lblEstado;

    // Busqueda en curso; si el usuario sigue escribiendo se cancela la anterior
    // para que un resultado viejo no sobrescriba la tabla.
    private SwingWorker<List<Paciente>, Void> busquedaActual;

    private int idPacienteSeleccionado = -1;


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
        btnExportar = new JButton("Exportar CSV");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnExportar);
        JButton btnSalirFormulario = new JButton("Salir"); btnSalirFormulario.addActionListener(e -> dispose()); panelBotones.add(btnSalirFormulario);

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

        lblEstado = new JLabel("Listo.");
        lblEstado.setBorder(BorderFactory.createEmptyBorder(0, 15, 8, 15));
        getContentPane().add(lblEstado, BorderLayout.SOUTH);

        pack();
        setSize(950, 650);
        setLocationRelativeTo(null);
    }

    private void agregarCampo(JPanel panel, String etiqueta,
            JTextField campo) {

        panel.add(new JLabel(etiqueta));
        panel.add(campo);
    }



    private void configurarMenuImportacionExportacion() {
        JMenuBar barra = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        JMenu menuDatos = new JMenu("Importar / Exportar");
        JMenuItem importarCsv = new JMenuItem("Importar pacientes CSV...");
        JMenuItem exportarCsv = new JMenuItem("Exportar pacientes CSV...");
        JMenuItem importarDat = new JMenuItem("Importar pacientes DAT...");
        JMenuItem exportarDat = new JMenuItem("Exportar pacientes DAT...");
        importarCsv.addActionListener(e -> importarPacientesCSV());
        exportarCsv.addActionListener(e -> exportarPacientesCSV());
        importarDat.addActionListener(e -> importarPacientesDAT());
        exportarDat.addActionListener(e -> exportarPacientesDAT());
        menuDatos.add(importarCsv); menuDatos.add(exportarCsv);
        menuDatos.addSeparator(); menuDatos.add(importarDat); menuDatos.add(exportarDat);
        JMenuItem salir = new JMenuItem("Salir"); salir.addActionListener(e -> dispose());
        menuArchivo.add(menuDatos); menuArchivo.addSeparator(); menuArchivo.add(salir); barra.add(menuArchivo); setJMenuBar(barra);
        boolean administrador = usuarioActual != null && usuarioActual.esAdministrador();
        menuDatos.setEnabled(administrador);
        importarCsv.setEnabled(administrador); exportarCsv.setEnabled(administrador);
        importarDat.setEnabled(administrador); exportarDat.setEnabled(administrador);
        if (btnExportar != null) btnExportar.setEnabled(administrador);
    }

    private boolean validarPermisoTransferencia() {
        if (usuarioActual != null && usuarioActual.esAdministrador()) return true;
        JOptionPane.showMessageDialog(this, "La importación y exportación de pacientes es exclusiva del administrador.",
                "Acceso denegado", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private File seleccionarArchivo(String titulo, String extension, boolean guardar) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(titulo);
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo " + extension.toUpperCase(), extension));
        int resultado = guardar ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (resultado != JFileChooser.APPROVE_OPTION) return null;
        File f=chooser.getSelectedFile();
        if(guardar && !f.getName().toLowerCase().endsWith("."+extension))
            f=new File(f.getParentFile(),f.getName()+"."+extension);
        return f;
    }

    private void importarPacientesCSV() {
        if (!validarPermisoTransferencia()) return;
        File archivo=seleccionarArchivo("Seleccionar CSV de pacientes","csv",false);
        if(archivo==null)return;
        ejecutarImportacion(archivo, true);
    }

    private void importarPacientesDAT() {
        if (!validarPermisoTransferencia()) return;
        File archivo=seleccionarArchivo("Seleccionar DAT de pacientes","dat",false);
        if(archivo==null)return;
        ejecutarImportacion(archivo, false);
    }

    private void ejecutarImportacion(File archivo, boolean csv) {
        if (!validarPermisoTransferencia()) return;
        establecerBotones(false); mostrarTrabajando("Importando pacientes...");
        SwingWorker<Integer,Void> worker=new SwingWorker<>() {
            protected Integer doInBackground() throws Exception {
                return csv ? ImportadorCSV.importarPacientes(archivo,pacienteDAO)
                           : TransferenciaDAT.importarPacientes(archivo,pacienteDAO);
            }
            protected void done() {
                try {
                    int n=get(); mostrarListo(n+" paciente(s) importado(s).");
                    JOptionPane.showMessageDialog(FrmPaciente.this,
                        n+" paciente(s) importado(s). Los registros con identificación duplicada se omitieron.");
                    cargarPacientes();
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(FrmPaciente.this,"Error al importar: "+ex.getMessage(),
                        "Importación",JOptionPane.ERROR_MESSAGE);
                    mostrarListo("Error al importar.");
                } finally { establecerBotones(true); }
            }
        }; worker.execute();
    }

    private void exportarPacientesDAT() {
        if (!validarPermisoTransferencia()) return;
        File archivo=seleccionarArchivo("Guardar respaldo DAT de pacientes","dat",true);
        if(archivo==null)return;
        establecerBotones(false); mostrarTrabajando("Exportando pacientes DAT...");
        SwingWorker<Integer,Void> worker=new SwingWorker<>() {
            protected Integer doInBackground() throws Exception {
                List<Paciente> lista=pacienteDAO.listarTodos();
                TransferenciaDAT.exportarPacientes(archivo,lista); return lista.size();
            }
            protected void done() {
                try { JOptionPane.showMessageDialog(FrmPaciente.this,get()+" paciente(s) exportado(s).");
                    mostrarListo("Respaldo DAT creado."); }
                catch(Exception ex){JOptionPane.showMessageDialog(FrmPaciente.this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
                finally{establecerBotones(true);}
            }
        };worker.execute();
    }

    private void configurarEventos() {

        btnGuardar.addActionListener(e -> guardarPaciente());

        btnModificar.addActionListener(e -> modificarPaciente());

        btnEliminar.addActionListener(e -> eliminarPaciente());

        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnExportar.addActionListener(e -> exportarPacientesCSV());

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
    btnExportar.setEnabled(false);
    mostrarTrabajando("Cargando pacientes desde la base de datos...");

    SwingWorker<List<Paciente>, Void> worker =
            new SwingWorker<>() {

        @Override
        protected List<Paciente> doInBackground() throws Exception {

            // Se ejecuta en un hilo aparte; el DAO abre su propia conexion.
            return pacienteDAO.listarTodos();
        }

        @Override
        protected void done() {

            try {

                List<Paciente> pacientes = get();

                mostrarPacientes(pacientes);
                mostrarListo(pacientes.size() + " paciente(s) cargado(s).");

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                JOptionPane.showMessageDialog(
                        FrmPaciente.this,
                        "La operación fue interrumpida."
                );

            } catch (ExecutionException e) {

                mostrarListo("No se pudieron cargar los pacientes.");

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
                btnExportar.setEnabled(usuarioActual != null && usuarioActual.esAdministrador());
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

        // Si todavia corre una busqueda anterior, se cancela.
        if (busquedaActual != null && !busquedaActual.isDone()) {
            busquedaActual.cancel(true);
        }

        mostrarTrabajando("Buscando pacientes...");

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

            if (isCancelled()) {
                return; // Una busqueda mas reciente se encarga de la tabla.
            }

            try {

                List<Paciente> resultado = get();
                mostrarPacientes(resultado);
                mostrarListo(resultado.size() + " paciente(s) encontrado(s).");

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (ExecutionException e) {

                mostrarListo("Error en la busqueda.");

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

    busquedaActual = worker;
    worker.execute();
    }


    /**
     * Exportacion CSV (Integrante 4).
     * 1. Abre el JFileChooser para elegir donde guardar.
     * 2. En segundo plano (SwingWorker) consulta los pacientes y genera el CSV.
     * 3. Al terminar informa el resultado con JOptionPane.
     */
    private void exportarPacientesCSV() {
        if (!validarPermisoTransferencia()) return;

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar listado de pacientes");
        selector.setFileFilter(
                new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File("pacientes.csv"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return; // El usuario cancelo.
        }

        File archivo = ExportadorCSV.asegurarExtension(selector.getSelectedFile());

        if (archivo.exists()) {
            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "El archivo " + archivo.getName()
                    + " ya existe. ¿Desea reemplazarlo?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        establecerBotones(false);
        mostrarTrabajando("Exportando pacientes a " + archivo.getName() + "...");

        SwingWorker<Integer, Void> worker = new SwingWorker<>() {

            @Override
            protected Integer doInBackground() throws Exception {

                // Hilo de fondo: consulta (con su propia conexion) y escribe el archivo.
                List<Paciente> pacientes = pacienteDAO.listarTodos();
                return ExportadorCSV.exportarPacientes(archivo, pacientes);
            }

            @Override
            protected void done() {

                try {

                    int cantidad = get();
                    mostrarListo("Exportacion terminada: " + cantidad
                            + " paciente(s).");

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            "Se exportaron " + cantidad + " paciente(s) a:\n"
                            + archivo.getAbsolutePath(),
                            "Exportacion CSV",
                            JOptionPane.INFORMATION_MESSAGE);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {

                    mostrarListo("No se pudo exportar.");

                    Throwable causa = e.getCause();
                    String tipo = causa instanceof SQLException
                            ? "No se pudieron consultar los pacientes"
                            : "No se pudo escribir el archivo";

                    JOptionPane.showMessageDialog(
                            FrmPaciente.this,
                            tipo + ":\n" + causa.getMessage(),
                            "Error al exportar",
                            JOptionPane.ERROR_MESSAGE);

                } finally {

                    establecerBotones(true);
                }
            }
        };

        worker.execute();
    }


    /** Muestra en la barra de estado que hay una tarea en curso. */
    private void mostrarTrabajando(String mensaje) {
        lblEstado.setText(mensaje);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    }

    /** Vuelve la ventana a su estado normal. */
    private void mostrarListo(String mensaje) {
        lblEstado.setText(mensaje);
        setCursor(Cursor.getDefaultCursor());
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
    btnExportar.setEnabled(habilitados && usuarioActual != null && usuarioActual.esAdministrador());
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

