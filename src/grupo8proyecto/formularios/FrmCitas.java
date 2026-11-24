/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package grupo8proyecto.formularios;

import grupo8proyecto.dao.CitaDAO;
import grupo8proyecto.modelo.Cita;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.awt.Cursor;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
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

    public FrmCitas() {
        initComponents();
        setTitle(TITULO);
        setLocationRelativeTo(null);

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Identificación", "Paciente", "Fecha", "Hora", "Motivo", "Estado"}, 0);
        tblCitas.setModel(modelo);
        tblCitas.setDefaultEditor(Object.class, null); // para que no se puedan editar las celdas

        cargarTodas();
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

    // Valida el formulario y arma la Cita. Si algo esta mal, muestra el aviso y devuelve null.
    // idCitaActual: 0 si es una cita nueva, o el id de la cita que se está modificando.
    private Cita leerFormulario(int idCitaActual) throws SQLException {
        String identificacion = txtIdentificacion.getText().trim();
        String textoFecha = txtFecha.getText().trim();
        String motivo = txtMotivo.getText().trim();
        String estado = cmbEstado.getSelectedItem().toString();

        // 1. Campos obligatorios
        if (identificacion.isEmpty() || textoFecha.isEmpty() || motivo.isEmpty()) {
            mostrarAviso("Complete la identificación del paciente, la fecha y el motivo.");
            return null;
        }

        // 2. Largo del motivo (en la tabla es VARCHAR(150))
        if (motivo.length() > 150) {
            mostrarAviso("El motivo no puede tener más de 150 caracteres.");
            return null;
        }

        // 3. Formato de la fecha
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(textoFecha);
        } catch (DateTimeParseException ex) {
            mostrarAviso("La fecha debe tener el formato aaaa-mm-dd, por ejemplo 2026-11-30.");
            return null;
        }

        // 4. No se agenda en el pasado (solo se permite si la cita ya fue atendida o cancelada)
        boolean citaActiva = estado.equals("Pendiente") || estado.equals("Confirmada");
        if (citaActiva && fecha.isBefore(LocalDate.now())) {
            mostrarAviso("No se pueden agendar citas pendientes o confirmadas en fechas anteriores a hoy.");
            return null;
        }

        // 5. El paciente debe existir
        int idPaciente = dao.buscarIdPaciente(identificacion);
        if (idPaciente == 0) {
            mostrarAviso("No existe un paciente con esa identificación.");
            return null;
        }

        // 6. El horario no puede estar ocupado
        LocalTime hora = LocalTime.parse(cmbHora.getSelectedItem().toString());
        if (dao.horarioOcupado(fecha, hora, idCitaActual)) {
            mostrarAviso("Ya hay una cita registrada el " + fecha + " a las " + hora + ".");
            return null;
        }

        // 7. El paciente no puede tener otra cita activa ese mismo día
        if (!estado.equals("Cancelada") && dao.pacienteTieneCitaEseDia(idPaciente, fecha, idCitaActual)) {
            mostrarAviso("Ese paciente ya tiene otra cita ese mismo día.");
            return null;
        }

        Cita cita = new Cita(idPaciente, fecha, hora, motivo, estado);
        cita.setIdCita(idCitaActual);
        return cita;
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

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(40, 40, 40)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel2)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel3)))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(136, 136, 136)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel4)
                                .addComponent(jLabel5))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(3, 3, 3)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(29, 29, 29)
                                        .addComponent(btnEliminar)
                                        .addGap(39, 39, 39)
                                        .addComponent(btnLimpiar))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnAgregar)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnModificar)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnCancelarCita)))))))
                .addGap(136, 136, 136)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnMostrarTodas)
                        .addGap(172, 172, 172))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(txtFiltroFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(227, 227, 227))
                                    .addComponent(btnNuevoPaciente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(btnBuscar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnFiltrar, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(65, 65, 65))))
            .addComponent(jScrollPane2)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(cmbHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)
                            .addComponent(btnBuscar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtFiltroFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnFiltrar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnMostrarTodas)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAgregar)
                    .addComponent(btnModificar)
                    .addComponent(btnCancelarCita))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar)
                    .addComponent(btnNuevoPaciente))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 64, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaActionPerformed

    private void cmbHoraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbHoraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbHoraActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        try {
            Cita cita = leerFormulario(0);
            if (cita != null) {
                dao.insertar(cita);
                JOptionPane.showMessageDialog(this, "Cita registrada correctamente.");
                limpiarFormulario();
                cargarTodas();
            }
        } catch (SQLException ex) {
            mostrarError("No se pudo registrar la cita.", ex);
        }
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        if (idSeleccionado == 0) {
            mostrarAviso("Seleccione en la tabla la cita que desea modificar.");
        } else {
            try {
                Cita cita = leerFormulario(idSeleccionado);
                if (cita != null) {
                    dao.modificar(cita);
                    JOptionPane.showMessageDialog(this, "Cita modificada correctamente.");
                    limpiarFormulario();
                    cargarTodas();
                }
            } catch (SQLException ex) {
                mostrarError("No se pudo modificar la cita.", ex);
            }
        }
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnCancelarCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCitaActionPerformed
        if (idSeleccionado == 0) {
            mostrarAviso("Seleccione en la tabla la cita que desea cancelar.");
        } else {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "¿Desea cancelar esta cita?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                try {
                    dao.cancelar(idSeleccionado);
                    JOptionPane.showMessageDialog(this, "La cita fue cancelada.");
                    limpiarFormulario();
                    cargarTodas();
                } catch (SQLException ex) {
                    mostrarError("No se pudo cancelar la cita.", ex);
                }
            }
        }
    }//GEN-LAST:event_btnCancelarCitaActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (idSeleccionado == 0) {
            mostrarAviso("Seleccione en la tabla la cita que desea eliminar.");
        } else {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que desea eliminar esta cita? Esta accion no se puede deshacer.",
                    "Confirmar eliminacion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta == JOptionPane.YES_OPTION) {
                try {
                    dao.eliminar(idSeleccionado);
                    JOptionPane.showMessageDialog(this, "Cita eliminada.");
                    limpiarFormulario();
                    cargarTodas();
                } catch (SQLException ex) {
                    mostrarError("No se pudo eliminar la cita.", ex);
                }
            }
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
