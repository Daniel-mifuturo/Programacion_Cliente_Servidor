/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package grupo8proyecto.formularios;

import grupo8proyecto.dao.CitaDAO;
import grupo8proyecto.modelo.Cita;
import grupo8proyecto.modelo.Usuario;
import grupo8proyecto.utilidades.TransferenciaDAT;
import grupo8proyecto.utilidades.TransferenciaCSV;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.awt.Cursor;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author gianm
 */
public class FrmCitas extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmCitas.class.getName());

    private static final String TITULO = "Gestión de citas - Clínica DLM";

    private final CitaDAO dao = new CitaDAO();
    private DefaultTableModel modelo;
    private int idSeleccionado = 0; // 0 = ninguna cita seleccionada
    private SwingWorker<List<Cita>, Void> consultaActual; // consulta en segundo plano en curso
    private Usuario usuarioActual;

    public FrmCitas() { this(null); }

    public FrmCitas(Usuario usuario) {
        this.usuarioActual = usuario;
        initComponents();
        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        aplicarEstilo();
        setTitle(TITULO);
        setLocationRelativeTo(null);

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Identificación", "Paciente", "Fecha", "Hora", "Motivo", "Estado"}, 0);
        tblCitas.setModel(modelo);
        tblCitas.setDefaultEditor(Object.class, null);

        configurarMenuDAT();
        cargarTodas();
    }



    private void aplicarEstilo() {
        // Se conserva el estilo Swing predeterminado para mantener
        // consistencia visual con FrmPaciente y el resto del sistema.
        setSize(1000, 680);
        setMinimumSize(new java.awt.Dimension(900, 600));
        tblCitas.setRowHeight(24);
    }

    private void configurarMenuDAT() {
        JMenuBar barra = new JMenuBar();
        JMenu archivo = new JMenu("Archivo");
        JMenu datos = new JMenu("Importar / Exportar");
        JMenuItem expCsv = new JMenuItem("Exportar citas CSV...");
        JMenuItem impCsv = new JMenuItem("Importar citas CSV...");
        JMenuItem expDat = new JMenuItem("Exportar citas DAT...");
        JMenuItem impDat = new JMenuItem("Importar citas DAT...");
        JMenuItem salir = new JMenuItem("Salir");
        expCsv.addActionListener(e -> exportarCitas("CSV"));
        impCsv.addActionListener(e -> importarCitas("CSV"));
        expDat.addActionListener(e -> exportarCitas("DAT"));
        impDat.addActionListener(e -> importarCitas("DAT"));
        salir.addActionListener(e -> dispose());
        datos.add(expCsv); datos.add(impCsv); datos.addSeparator(); datos.add(expDat); datos.add(impDat);
        archivo.add(datos); archivo.addSeparator(); archivo.add(salir); barra.add(archivo); setJMenuBar(barra);
        boolean administrador = usuarioActual != null && usuarioActual.esAdministrador();
        datos.setEnabled(administrador);
        expCsv.setEnabled(administrador); impCsv.setEnabled(administrador);
        expDat.setEnabled(administrador); impDat.setEnabled(administrador);
    }

    private boolean validarPermisoTransferencia() {
        if (usuarioActual != null && usuarioActual.esAdministrador()) return true;
        JOptionPane.showMessageDialog(this, "La importación y exportación de citas es exclusiva del administrador.",
                "Acceso denegado", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    private File seleccionarArchivo(String titulo,String ext,boolean guardar){
        JFileChooser chooser=new JFileChooser();chooser.setDialogTitle(titulo);chooser.setFileFilter(new FileNameExtensionFilter("Archivo "+ext.toUpperCase()+" (*."+ext+")",ext));
        int r=guardar?chooser.showSaveDialog(this):chooser.showOpenDialog(this);if(r!=JFileChooser.APPROVE_OPTION)return null;File f=chooser.getSelectedFile();
        if(guardar&&!f.getName().toLowerCase().endsWith("."+ext))f=new File(f.getParentFile(),f.getName()+"."+ext);return f;
    }
    private void exportarCitas(String formato){
        if (!validarPermisoTransferencia()) return;
        File f=seleccionarArchivo("Guardar citas "+formato,formato.toLowerCase(),true);if(f==null)return;
        SwingWorker<Integer,Void>w=new SwingWorker<>(){protected Integer doInBackground()throws Exception{List<Cita> list=dao.listar();if(formato.equals("CSV"))return TransferenciaCSV.exportarCitas(f,list);TransferenciaDAT.exportarCitas(f,list);return list.size();}
        protected void done(){try{JOptionPane.showMessageDialog(FrmCitas.this,get()+" cita(s) exportada(s).");}catch(Exception ex){JOptionPane.showMessageDialog(FrmCitas.this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}}};w.execute();
    }
    private void importarCitas(String formato){
        if (!validarPermisoTransferencia()) return;
        File f=seleccionarArchivo("Seleccionar citas "+formato,formato.toLowerCase(),false);if(f==null)return;
        SwingWorker<Integer,Void>w=new SwingWorker<>(){protected Integer doInBackground()throws Exception{return formato.equals("CSV")?TransferenciaCSV.importarCitas(f,dao):TransferenciaDAT.importarCitas(f,dao);}
        protected void done(){try{JOptionPane.showMessageDialog(FrmCitas.this,get()+" cita(s) importada(s). Se omitieron registros duplicados, conflictos y pacientes inexistentes cuando corresponde.");cargarTodas();}catch(Exception ex){JOptionPane.showMessageDialog(FrmCitas.this,"Error al importar: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}}};w.execute();
    }

    // ================= METODOS DE APOYO =================
    private void mostrarEnTabla(List<Cita> lista) {
        modelo.setRowCount(0);
        for (Cita c : lista) {
            modelo.addRow(new Object[]{
                c.getIdCita(),
                c.getIdentificacionPaciente(),
                c.getNombrePaciente(),
                c.getFecha(),
                c.getHora(),
                c.getMotivo(),
                c.getEstado()
            });
        }
    }

    private void cargarTodas() {
        consultarEnSegundoPlano("Cargando citas...", dao::listar,
                "No se pudieron cargar las citas.");
    }

    /** Operacion de consulta que se ejecuta en el hilo de fondo. */
    @FunctionalInterface
    private interface ConsultaCitas {
        List<Cita> ejecutar() throws SQLException;
    }

    /**
     * Concurrencia con SwingWorker (Integrante 4).
     * La consulta a MySQL corre en un hilo aparte (doInBackground), con su
     * propia conexion abierta por el DAO, para que la ventana no se congele.
     * Mientras tanto se muestra el cursor de espera y "Cargando..." en el titulo.
     * La tabla solo se actualiza en done(), que corre en el hilo de Swing.
     */
    private void consultarEnSegundoPlano(String mensaje, ConsultaCitas consulta,
            String mensajeError) {

        if (consultaActual != null && !consultaActual.isDone()) {
            consultaActual.cancel(true); // gana la consulta mas reciente
        }

        setTitle(TITULO + " - " + mensaje);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnBuscar.setEnabled(false);
        btnFiltrar.setEnabled(false);
        btnMostrarTodas.setEnabled(false);

        SwingWorker<List<Cita>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Cita> doInBackground() throws SQLException {
                return consulta.ejecutar();
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                setTitle(TITULO);
                setCursor(Cursor.getDefaultCursor());
                btnBuscar.setEnabled(true);
                btnFiltrar.setEnabled(true);
                btnMostrarTodas.setEnabled(true);
                try {
                    List<Cita> lista = get();
                    mostrarEnTabla(lista);
                    setTitle(TITULO + " - " + lista.size() + " cita(s)");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    if (causa instanceof SQLException) {
                        mostrarError(mensajeError, (SQLException) causa);
                    } else {
                        JOptionPane.showMessageDialog(FrmCitas.this,
                                mensajeError + "\nDetalle: " + causa.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        };
        consultaActual = worker;
        worker.execute();
    }

    private void limpiarFormulario() {
        txtIdentificacion.setText("");
        txtFecha.setText("");
        txtMotivo.setText("");
        cmbHora.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        idSeleccionado = 0;
        tblCitas.clearSelection();
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Revise los datos", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(String mensaje, SQLException ex) {
        JOptionPane.showMessageDialog(this, mensaje + "\nDetalle: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Solo valida campos y construye el objeto en el EDT.
    // Las validaciones que consultan MySQL se ejecutan dentro del SwingWorker.
    private Cita leerFormulario(int idCitaActual) {
        String identificacion = txtIdentificacion.getText().trim();
        String textoFecha = txtFecha.getText().trim();
        String motivo = txtMotivo.getText().trim();
        String estado = cmbEstado.getSelectedItem().toString();

        if (identificacion.isEmpty() || textoFecha.isEmpty() || motivo.isEmpty()) {
            mostrarAviso("Complete la identificación del paciente, la fecha y el motivo.");
            return null;
        }
        if (motivo.length() > 150) {
            mostrarAviso("El motivo no puede tener más de 150 caracteres.");
            return null;
        }

        LocalDate fecha;
        LocalTime hora;
        try {
            fecha = LocalDate.parse(textoFecha);
            hora = LocalTime.parse(cmbHora.getSelectedItem().toString());
        } catch (DateTimeParseException ex) {
            mostrarAviso("La fecha debe tener el formato aaaa-mm-dd, por ejemplo 2026-11-30.");
            return null;
        }

        boolean citaActiva = estado.equals("Pendiente") || estado.equals("Confirmada");
        if (citaActiva && fecha.isBefore(LocalDate.now())) {
            mostrarAviso("No se pueden agendar citas pendientes o confirmadas en fechas anteriores a hoy.");
            return null;
        }

        Cita cita = new Cita(0, fecha, hora, motivo, estado);
        cita.setIdCita(idCitaActual);
        // La identificación se conserva temporalmente en el campo del modelo
        // para resolver el id del paciente dentro del hilo de fondo.
        cita.setIdentificacionPaciente(identificacion);
        return cita;
    }

    /**
     * Resuelve el paciente y verifica conflictos de horario en el hilo de fondo.
     * Nunca se ejecutan consultas JDBC desde el Event Dispatch Thread.
     */
    private void validarCitaEnBD(Cita cita, int idCitaActual) throws SQLException {
        int idPaciente = dao.buscarIdPaciente(cita.getIdentificacionPaciente());
        if (idPaciente == 0) {
            throw new IllegalArgumentException("No existe un paciente con esa identificación.");
        }
        if (dao.horarioOcupado(cita.getFecha(), cita.getHora(), idCitaActual)) {
            throw new IllegalArgumentException("Ya hay una cita registrada el "
                    + cita.getFecha() + " a las " + cita.getHora() + ".");
        }
        if (!"Cancelada".equals(cita.getEstado())
                && dao.pacienteTieneCitaEseDia(idPaciente, cita.getFecha(), idCitaActual)) {
            throw new IllegalArgumentException("Ese paciente ya tiene otra cita ese mismo día.");
        }
        cita.setIdPaciente(idPaciente);
    }

    private void ejecutarOperacionCita(String mensaje, Cita cita, int tipoOperacion) {
        // tipoOperacion: 1 insertar, 2 modificar, 3 cancelar, 4 eliminar.
        cambiarEstadoOperaciones(true, mensaje);
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                if (tipoOperacion == 1 || tipoOperacion == 2) {
                    validarCitaEnBD(cita, cita.getIdCita());
                }
                switch (tipoOperacion) {
                    case 1:
                        dao.insertar(cita);
                        return "Cita registrada correctamente.";
                    case 2:
                        dao.modificar(cita);
                        return "Cita modificada correctamente.";
                    case 3:
                        dao.cancelar(cita.getIdCita());
                        return "La cita fue cancelada.";
                    case 4:
                        dao.eliminar(cita.getIdCita());
                        return "Cita eliminada.";
                    default:
                        throw new IllegalStateException("Tipo de operación no válido.");
                }
            }

            @Override
            protected void done() {
                cambiarEstadoOperaciones(false, TITULO);
                try {
                    JOptionPane.showMessageDialog(FrmCitas.this, get(),
                            "Operación exitosa", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormulario();
                    cargarTodas();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(FrmCitas.this,
                            "La operación fue interrumpida.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    if (causa instanceof IllegalArgumentException) {
                        mostrarAviso(causa.getMessage());
                    } else if (causa instanceof SQLException) {
                        mostrarError("No se pudo completar la operación de la cita.",
                                (SQLException) causa);
                    } else {
                        JOptionPane.showMessageDialog(FrmCitas.this,
                                "No se pudo completar la operación.\nDetalle: "
                                + (causa == null ? ex.getMessage() : causa.getMessage()),
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        };
        worker.execute();
    }

    private void cambiarEstadoOperaciones(boolean ocupado, String mensaje) {
        btnAgregar.setEnabled(!ocupado);
        btnModificar.setEnabled(!ocupado);
        btnCancelarCita.setEnabled(!ocupado);
        btnEliminar.setEnabled(!ocupado);
        btnLimpiar.setEnabled(!ocupado);
        btnNuevoPaciente.setEnabled(!ocupado);
        btnBuscar.setEnabled(!ocupado);
        btnFiltrar.setEnabled(!ocupado);
        btnMostrarTodas.setEnabled(!ocupado);
        txtIdentificacion.setEnabled(!ocupado);
        txtFecha.setEnabled(!ocupado);
        cmbHora.setEnabled(!ocupado);
        txtMotivo.setEnabled(!ocupado);
        cmbEstado.setEnabled(!ocupado);
        txtBuscar.setEnabled(!ocupado);
        txtFiltroFecha.setEnabled(!ocupado);
        tblCitas.setEnabled(!ocupado);
        setCursor(ocupado
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
        setTitle(ocupado ? TITULO + " - " + mensaje : TITULO);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        txtIdentificacion = new javax.swing.JTextField();
        txtFecha = new javax.swing.JTextField();
        cmbHora = new javax.swing.JComboBox<>();
        txtMotivo = new javax.swing.JTextField();
        cmbEstado = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        btnAgregar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnCancelarCita = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtFiltroFecha = new javax.swing.JTextField();
        btnFiltrar = new javax.swing.JButton();
        btnMostrarTodas = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCitas = new javax.swing.JTable();
        btnNuevoPaciente = new javax.swing.JButton();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Citas - Clinica Odontologica DLM");

        txtFecha.addActionListener(this::txtFechaActionPerformed);

        cmbHora.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00" }));
        cmbHora.addActionListener(this::cmbHoraActionPerformed);

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pendiente", "Confirmada", "Cancelada", "Atendida" }));

        jLabel1.setText("Identificacion del paciente:");

        jLabel2.setText("Fecha(aaaa-mm-dd):");

        jLabel3.setText("Hora:");

        jLabel4.setText("Motivo:");

        jLabel5.setText("Estado:");

        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);

        btnModificar.setText("Modificar");
        btnModificar.addActionListener(this::btnModificarActionPerformed);

        btnCancelarCita.setText("Cancelar cita");
        btnCancelarCita.addActionListener(this::btnCancelarCitaActionPerformed);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        jLabel6.setText("Buscar paciente:");

        jLabel7.setText("Fecha:");

        btnFiltrar.setText("Filtrar por fecha");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);

        btnMostrarTodas.setText("Mostrar todas");
        btnMostrarTodas.addActionListener(this::btnMostrarTodasActionPerformed);

        tblCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblCitas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCitasMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblCitas);

        btnNuevoPaciente.setText("Nuevo paciente con cita");
        btnNuevoPaciente.addActionListener(this::btnNuevoPacienteActionPerformed);

        getContentPane().setLayout(new java.awt.BorderLayout(10, 10));
        javax.swing.JPanel principal = new javax.swing.JPanel(new java.awt.BorderLayout(10, 10));
        principal.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));

        javax.swing.JPanel datos = new javax.swing.JPanel(new java.awt.GridBagLayout());
        datos.setBorder(javax.swing.BorderFactory.createTitledBorder("Información de la cita"));
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.insets = new java.awt.Insets(5, 7, 5, 7);
        gc.anchor = java.awt.GridBagConstraints.WEST;
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.weightx = 0;
        gc.gridx = 0; gc.gridy = 0; datos.add(jLabel1, gc);
        gc.gridy++; datos.add(jLabel2, gc);
        gc.gridy++; datos.add(jLabel3, gc);
        gc.gridy++; datos.add(jLabel4, gc);
        gc.gridy++; datos.add(jLabel5, gc);
        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1; datos.add(txtIdentificacion, gc);
        gc.gridy++; datos.add(txtFecha, gc);
        gc.gridy++; datos.add(cmbHora, gc);
        gc.gridy++; datos.add(txtMotivo, gc);
        gc.gridy++; datos.add(cmbEstado, gc);

        javax.swing.JPanel acciones = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 8));
        acciones.add(btnAgregar); acciones.add(btnModificar); acciones.add(btnCancelarCita);
        acciones.add(btnEliminar); acciones.add(btnLimpiar); acciones.add(btnNuevoPaciente);
        javax.swing.JButton btnSalir = new javax.swing.JButton("Salir"); btnSalir.addActionListener(e -> dispose()); acciones.add(btnSalir);

        javax.swing.JPanel busqueda = new javax.swing.JPanel(new java.awt.GridBagLayout());
        busqueda.setBorder(javax.swing.BorderFactory.createTitledBorder("Buscar y filtrar citas"));
        java.awt.GridBagConstraints bc = new java.awt.GridBagConstraints();
        bc.insets = new java.awt.Insets(4, 6, 4, 6); bc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        bc.gridx = 0; bc.gridy = 0; bc.weightx = 0; busqueda.add(jLabel6, bc);
        bc.gridx = 1; bc.weightx = 1; busqueda.add(txtBuscar, bc);
        bc.gridx = 2; bc.weightx = 0; busqueda.add(btnBuscar, bc);
        bc.gridx = 0; bc.gridy = 1; busqueda.add(jLabel7, bc);
        bc.gridx = 1; bc.weightx = 1; busqueda.add(txtFiltroFecha, bc);
        bc.gridx = 2; bc.weightx = 0; busqueda.add(btnFiltrar, bc);
        bc.gridx = 3; busqueda.add(btnMostrarTodas, bc);

        javax.swing.JPanel superior = new javax.swing.JPanel(new java.awt.BorderLayout(8, 8));
        superior.add(datos, java.awt.BorderLayout.NORTH);
        superior.add(acciones, java.awt.BorderLayout.CENTER);
        superior.add(busqueda, java.awt.BorderLayout.SOUTH);
        principal.add(superior, java.awt.BorderLayout.NORTH);
        principal.add(jScrollPane2, java.awt.BorderLayout.CENTER);
        getContentPane().add(principal, java.awt.BorderLayout.CENTER);
        pack();
        setSize(1000, 680);
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaActionPerformed

    private void cmbHoraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbHoraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbHoraActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        Cita cita = leerFormulario(0);
        if (cita != null) {
            ejecutarOperacionCita("Guardando cita...", cita, 1);
        }
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        if (idSeleccionado == 0) {
            mostrarAviso("Seleccione en la tabla la cita que desea modificar.");
            return;
        }
        Cita cita = leerFormulario(idSeleccionado);
        if (cita != null) {
            ejecutarOperacionCita("Modificando cita...", cita, 2);
        }
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnCancelarCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCitaActionPerformed
        if (idSeleccionado == 0) {
            mostrarAviso("Seleccione en la tabla la cita que desea cancelar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea cancelar esta cita?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            Cita cita = new Cita();
            cita.setIdCita(idSeleccionado);
            ejecutarOperacionCita("Cancelando cita...", cita, 3);
        }
    }//GEN-LAST:event_btnCancelarCitaActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (idSeleccionado == 0) {
            mostrarAviso("Seleccione en la tabla la cita que desea eliminar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar esta cita? Esta acción no se puede deshacer.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            Cita cita = new Cita();
            cita.setIdCita(idSeleccionado);
            ejecutarOperacionCita("Eliminando cita...", cita, 4);
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            cargarTodas();
        } else {
            consultarEnSegundoPlano("Buscando citas...",
                    () -> dao.buscarPorPaciente(texto),
                    "No se pudo hacer la búsqueda.");
        }
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFiltroFecha.getText().trim());
        } catch (DateTimeParseException ex) {
            mostrarAviso("Escriba la fecha con el formato aaaa-mm-dd, por ejemplo 2026-11-27.");
            return;
        }
        consultarEnSegundoPlano("Filtrando citas...",
                () -> dao.filtrarPorFecha(fecha),
                "No se pudo filtrar por fecha.");
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnMostrarTodasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMostrarTodasActionPerformed
        txtBuscar.setText("");
        txtFiltroFecha.setText("");
        cargarTodas();
    }//GEN-LAST:event_btnMostrarTodasActionPerformed

    private void tblCitasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCitasMouseClicked
        int fila = tblCitas.getSelectedRow();
        if (fila != -1) {
            idSeleccionado = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
            txtIdentificacion.setText(modelo.getValueAt(fila, 1).toString());
            txtFecha.setText(modelo.getValueAt(fila, 3).toString());
            cmbHora.setSelectedItem(modelo.getValueAt(fila, 4).toString());
            txtMotivo.setText(modelo.getValueAt(fila, 5).toString());
            cmbEstado.setSelectedItem(modelo.getValueAt(fila, 6).toString());
        }
    }//GEN-LAST:event_tblCitasMouseClicked

    private void btnNuevoPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoPacienteActionPerformed
        new FrmPacienteCita().setVisible(true);
    }//GEN-LAST:event_btnNuevoPacienteActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmCitas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCancelarCita;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnMostrarTodas;
    private javax.swing.JButton btnNuevoPaciente;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbHora;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tblCitas;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtFiltroFecha;
    private javax.swing.JTextField txtIdentificacion;
    private javax.swing.JTextField txtMotivo;
    // End of variables declaration//GEN-END:variables
}
