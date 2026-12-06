/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package grupo8proyecto.formularios;

import grupo8proyecto.dao.CitaDAO;
import grupo8proyecto.dao.CitaTransaccionDAO;
import grupo8proyecto.modelo.Cita;
import grupo8proyecto.modelo.Paciente;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;

/**
 *
 * @author gianm
 */
public class FrmPacienteCita extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmPacienteCita.class.getName());

    private final CitaDAO citaDao = new CitaDAO();
    private final CitaTransaccionDAO transaccionDao = new CitaTransaccionDAO();

    public FrmPacienteCita() {
        initComponents();
        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        setLocationRelativeTo(null);
    }

    // ================= METODOS DE APOYO =================
    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Revise los datos", JOptionPane.WARNING_MESSAGE);
    }

    private void limpiarFormulario() {
        txtIdentificacion.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtFechaNacimiento.setText("");
        txtFechaCita.setText("");
        txtMotivo.setText("");
        cmbHora.setSelectedIndex(0);
    }

    // Valida los datos en el EDT y ejecuta TODAS las consultas/transacciones
    // de MySQL en un SwingWorker para no congelar la interfaz.
    private void registrar() {
        final String identificacion = txtIdentificacion.getText().trim();
        final String nombre = txtNombre.getText().trim();
        final String telefono = txtTelefono.getText().trim();
        final String correo = txtCorreo.getText().trim();
        final String textoNacimiento = txtFechaNacimiento.getText().trim();
        final String textoFechaCita = txtFechaCita.getText().trim();
        final String motivo = txtMotivo.getText().trim();

        if (identificacion.isEmpty() || nombre.isEmpty() || telefono.isEmpty()
                || correo.isEmpty() || textoNacimiento.isEmpty()
                || textoFechaCita.isEmpty() || motivo.isEmpty()) {
            mostrarAviso("Todos los campos son obligatorios.");
            return;
        }
        if (!telefono.matches("[0-9]{8}")) {
            mostrarAviso("El telefono debe tener 8 numeros, sin guiones ni espacios.");
            return;
        }
        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            mostrarAviso("El formato del correo no es valido.");
            return;
        }
        if (nombre.length() > 100 || motivo.length() > 150) {
            mostrarAviso("El nombre admite hasta 100 caracteres y el motivo hasta 150.");
            return;
        }

        final LocalDate nacimiento;
        final LocalDate fechaCita;
        final LocalTime hora;
        try {
            nacimiento = LocalDate.parse(textoNacimiento);
            fechaCita = LocalDate.parse(textoFechaCita);
            hora = LocalTime.parse(cmbHora.getSelectedItem().toString());
        } catch (DateTimeParseException ex) {
            mostrarAviso("Las fechas deben tener el formato aaaa-mm-dd, por ejemplo 2026-12-02.");
            return;
        }

        if (nacimiento.isAfter(LocalDate.now())) {
            mostrarAviso("La fecha de nacimiento no puede ser futura.");
            return;
        }
        if (fechaCita.isBefore(LocalDate.now())) {
            mostrarAviso("La primera cita no puede ser en una fecha anterior a hoy.");
            return;
        }

        final Paciente paciente = new Paciente(
                0, identificacion, nombre, telefono, correo, nacimiento.toString());
        final Cita cita = new Cita(0, fechaCita, hora, motivo, "Pendiente");

        cambiarEstadoOperacion(true, "Registrando paciente y primera cita...");
        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                // Esta comprobacion tambien consulta MySQL: debe ejecutarse fuera del EDT.
                if (citaDao.buscarIdPaciente(identificacion) != 0) {
                    throw new IllegalArgumentException(
                            "Ya existe un paciente con esa identificacion. Para darle otra cita use la ventana de Citas.");
                }
                // El DAO realiza paciente + cita en una sola transaccion JDBC.
                return transaccionDao.registrarPacienteConCita(paciente, cita);
            }

            @Override
            protected void done() {
                cambiarEstadoOperacion(false, "Nuevo paciente con primera cita");
                try {
                    int idNuevo = get();
                    JOptionPane.showMessageDialog(FrmPacienteCita.this,
                            "Se registro al paciente " + nombre + " (id " + idNuevo + ")\n"
                            + "con su primera cita el " + fechaCita + " a las " + hora + ".",
                            "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormulario();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(FrmPacienteCita.this,
                            "La operacion fue interrumpida.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    String detalle = causa == null ? ex.getMessage() : causa.getMessage();
                    if (causa instanceof IllegalArgumentException) {
                        mostrarAviso(detalle);
                    } else if (causa instanceof SQLException) {
                        SQLException sqlEx = (SQLException) causa;
                        if (sqlEx.getErrorCode() == 1062
                                && sqlEx.getMessage() != null
                                && sqlEx.getMessage().contains("uq_citas_horario")) {
                            JOptionPane.showMessageDialog(FrmPacienteCita.this,
                                    "El horario del " + fechaCita + " a las " + hora
                                    + " ya esta ocupado.\n\nSe hizo rollback: no se guardo ni el paciente ni la cita.",
                                    "No se pudo registrar", JOptionPane.WARNING_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(FrmPacienteCita.this,
                                    "No se pudo completar el registro. La transaccion fue revertida.\nDetalle: " + detalle,
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(FrmPacienteCita.this,
                                "No se pudo completar el registro.\nDetalle: " + detalle,
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        };
        worker.execute();
    }

    private void cambiarEstadoOperacion(boolean ocupado, String titulo) {
        btnGuardar.setEnabled(!ocupado);
        btnLimpiar.setEnabled(!ocupado);
        btnCerrar.setEnabled(!ocupado);
        txtIdentificacion.setEnabled(!ocupado);
        txtNombre.setEnabled(!ocupado);
        txtTelefono.setEnabled(!ocupado);
        txtCorreo.setEnabled(!ocupado);
        txtFechaNacimiento.setEnabled(!ocupado);
        txtFechaCita.setEnabled(!ocupado);
        cmbHora.setEnabled(!ocupado);
        txtMotivo.setEnabled(!ocupado);
        setCursor(ocupado
                ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR)
                : java.awt.Cursor.getDefaultCursor());
        setTitle(ocupado ? titulo : "Nuevo paciente con primera cita");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jDialog1 = new javax.swing.JDialog();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtIdentificacion = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtCorreo = new javax.swing.JTextField();
        txtFechaNacimiento = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        cmbHora = new javax.swing.JComboBox<>();
        txtFechaCita = new javax.swing.JTextField();
        txtMotivo = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        javax.swing.GroupLayout jDialog1Layout = new javax.swing.GroupLayout(jDialog1.getContentPane());
        jDialog1.getContentPane().setLayout(jDialog1Layout);
        jDialog1Layout.setHorizontalGroup(
            jDialog1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog1Layout.setVerticalGroup(
            jDialog1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Nuevo paciente con primera cita");

        jLabel1.setText("Datos del paciente");

        jLabel2.setText("Identificacion:");

        jLabel3.setText("Nombre completo:");

        jLabel4.setText("Telefono:");

        jLabel5.setText("Correo:");

        jLabel6.setText("Fecha de nacimiento (aaaa-mm-dd):");

        txtIdentificacion.addActionListener(this::txtIdentificacionActionPerformed);

        jLabel7.setText("Primera Cita");

        jLabel8.setText("Fecha (aaaa-mm-dd):");

        jLabel9.setText("Hora:");

        jLabel10.setText("Motivo:");

        cmbHora.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00" }));

        btnGuardar.setText("Guardar paciente y cita");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(46, 46, 46)
                                .addComponent(jLabel1))
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtCorreo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                    .addComponent(txtTelefono, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtNombre, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtFechaNacimiento))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel7)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtMotivo))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbHora, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel8))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtFechaCita, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(85, 85, 85)
                        .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(67, 67, 67)
                        .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(62, 62, 62))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel7))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(txtFechaCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9)
                    .addComponent(cmbHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10)
                    .addComponent(txtMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(txtFechaNacimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(121, 121, 121)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimpiar)
                    .addComponent(btnCerrar)
                    .addComponent(btnGuardar))
                .addContainerGap(151, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtIdentificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdentificacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdentificacionActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        registrar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmPacienteCita().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbHora;
    private javax.swing.JDialog jDialog1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtFechaCita;
    private javax.swing.JTextField txtFechaNacimiento;
    private javax.swing.JTextField txtIdentificacion;
    private javax.swing.JTextField txtMotivo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
