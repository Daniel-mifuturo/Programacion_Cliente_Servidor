/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package grupo8proyecto.formularios;

import grupo8proyecto.modelo.Usuario;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import grupo8proyecto.dao.PacienteDAO;
import grupo8proyecto.dao.CitaDAO;
import grupo8proyecto.modelo.Paciente;
import grupo8proyecto.modelo.Cita;
import grupo8proyecto.utilidades.ExportadorCSV;
import grupo8proyecto.utilidades.ImportadorCSV;
import grupo8proyecto.utilidades.TransferenciaDAT;
import grupo8proyecto.utilidades.TransferenciaCSV;
import java.util.List;

/**
 *
 * @author daniel
 */
public class FrmMenuPrincipal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(FrmMenuPrincipal.class.getName());

    private Usuario usuarioActual;

    /**
     * Constructor sin parámetros.
     */
    public FrmMenuPrincipal() {
        initComponents();
        configurarMenuSuperior();
        cargarLogo();

        setTitle("Sistema de Gestión - Clínica DLM");
        setLocationRelativeTo(null);

        lblBienvenida.setText("Bienvenido");
        lblRol.setText("Rol: No identificado");

        configurarNombresBotones();
        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        configurarPermisos();
    }

    /**
     * Constructor que recibe el usuario autenticado.
     */
    public FrmMenuPrincipal(Usuario usuario) {

        initComponents();
        this.usuarioActual = usuario;
        configurarMenuSuperior();
        cargarLogo();

        setTitle("Sistema de Gestión - Clínica DLM");
        setLocationRelativeTo(null);

        configurarNombresBotones();

        if (usuarioActual != null) {

            lblBienvenida.setText(
                    "Bienvenido: " + usuarioActual.getNombreCompleto()
            );

            lblRol.setText(
                    "Rol: " + usuarioActual.getRol()
            );

        } else {

            lblBienvenida.setText("Bienvenido");
            lblRol.setText("Rol: No identificado");
        }

        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        configurarPermisos();
    }


    private void cargarLogo() {
        try {
            java.net.URL url=getClass().getResource("/grupo8proyecto/recursos/logo.png");
            if(url!=null) {
                ImageIcon icon=new ImageIcon(url);
                java.awt.Image img=icon.getImage().getScaledInstance(245,98,java.awt.Image.SCALE_SMOOTH);
                lblLogo.setIcon(new ImageIcon(img));
                lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }
        } catch(Exception ex) { logger.log(java.util.logging.Level.WARNING,"No se pudo cargar el logo",ex); }
    }

    private JMenu menuTransferencias;
    private JMenuItem menuImportarPacientes, menuExportarPacientes;
    private JMenuItem menuImportarCitas, menuExportarCitas;

    private void configurarMenuSuperior() {
        JMenuBar barra = new JMenuBar();
        JMenu menuSistema = new JMenu("Sistema");
        JMenuItem pacientes = new JMenuItem("Pacientes");
        JMenuItem citas = new JMenuItem("Citas");
        JMenuItem usuarios = new JMenuItem("Usuarios");
        JMenuItem bitacora = new JMenuItem("Bitácora");
        JMenuItem acerca = new JMenuItem("Acerca de");
        JMenuItem salir = new JMenuItem("Cerrar sesión");

        pacientes.addActionListener(e -> btnPacientesActionPerformed(null));
        citas.addActionListener(e -> btnCitasActionPerformed(null));
        usuarios.addActionListener(e -> btnUsuariosActionPerformed(null));
        bitacora.addActionListener(e -> btnBitacoraActionPerformed(null));
        acerca.addActionListener(e -> mostrarAcercaDe());
        salir.addActionListener(e -> jButton5ActionPerformed(null));

        menuSistema.add(pacientes);
        menuSistema.add(citas);
        menuSistema.addSeparator();
        menuSistema.add(usuarios);
        menuSistema.add(bitacora);
        menuSistema.addSeparator();
        menuSistema.add(acerca);
        menuSistema.addSeparator();
        menuSistema.add(salir);

        menuTransferencias = new JMenu("Exportar/Importar");
        menuImportarPacientes = new JMenuItem("Importar pacientes...");
        menuExportarPacientes = new JMenuItem("Exportar pacientes...");
        menuImportarCitas = new JMenuItem("Importar citas...");
        menuExportarCitas = new JMenuItem("Exportar citas...");

        menuImportarPacientes.addActionListener(e -> transferir("pacientes", false));
        menuExportarPacientes.addActionListener(e -> transferir("pacientes", true));
        menuImportarCitas.addActionListener(e -> transferir("citas", false));
        menuExportarCitas.addActionListener(e -> transferir("citas", true));

        menuTransferencias.add(menuImportarPacientes);
        menuTransferencias.add(menuExportarPacientes);
        menuTransferencias.addSeparator();
        menuTransferencias.add(menuImportarCitas);
        menuTransferencias.add(menuExportarCitas);

        barra.add(menuSistema);
        barra.add(menuTransferencias);
        setJMenuBar(barra);
        configurarPermisos();
    }

    private void transferir(String tipo, boolean exportar) {
        if(usuarioActual==null||!usuarioActual.esAdministrador()){JOptionPane.showMessageDialog(this,"Esta función es exclusiva del administrador.","Acceso denegado",JOptionPane.WARNING_MESSAGE);return;}
        String formato=(String)JOptionPane.showInputDialog(this,"Seleccione formato de archivo:",exportar?"Exportar":"Importar",JOptionPane.QUESTION_MESSAGE,null,new String[]{"CSV","DAT"},"CSV"); if(formato==null)return;
        JFileChooser ch=new JFileChooser(); ch.setFileFilter(new FileNameExtensionFilter("Archivo "+formato+" (*."+formato.toLowerCase()+")",formato.toLowerCase())); int result=exportar?ch.showSaveDialog(this):ch.showOpenDialog(this);if(result!=JFileChooser.APPROVE_OPTION)return; File f=ch.getSelectedFile(); String ext="."+formato.toLowerCase();if(exportar&&!f.getName().toLowerCase().endsWith(ext))f=new File(f.getParentFile(),f.getName()+ext);
        try { int n; if(tipo.equals("pacientes")){PacienteDAO dao=new PacienteDAO(); if(exportar){List<Paciente> list=dao.listarTodos();if(formato.equals("CSV"))n=ExportadorCSV.exportarPacientes(f,list);else{TransferenciaDAT.exportarPacientes(f,list);n=list.size();}}else n=formato.equals("CSV")?ImportadorCSV.importarPacientes(f,dao):TransferenciaDAT.importarPacientes(f,dao);}else{CitaDAO dao=new CitaDAO();if(exportar){List<Cita> list=dao.listar();if(formato.equals("CSV"))n=TransferenciaCSV.exportarCitas(f,list);else{TransferenciaDAT.exportarCitas(f,list);n=list.size();}}else n=formato.equals("CSV")?TransferenciaCSV.importarCitas(f,dao):TransferenciaDAT.importarCitas(f,dao);}
            JOptionPane.showMessageDialog(this,n+" registro(s) "+(exportar?"exportado(s)":"importado(s)")+" correctamente.","Transferencia "+formato,JOptionPane.INFORMATION_MESSAGE);
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error durante la transferencia: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
    }

    private void mostrarAcercaDe() {
        JOptionPane.showMessageDialog(this,
            "Sistema de base de datos para pacientes y citas Clínica Odontológica DLM\n"
            +"Curso: SC-303 Programación Cliente/Servidor Concurrente\n"
            +"Integrantes:\n"
            +"Cubillo Yataco Gianmarco | Carnet: FI26055873\n"
            +"Salas Orozco Derek Johel | Carnet: FI24040537\n"
            +"Sanchez Centeno Dereck Vinicio | Carnet: FI25050897\n"
            +"Solórzano Damaceno Daniel | Carnet: FI25046867\n",
            "Acerca de",JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Configura los nombres de los botones.
     */
    private void configurarNombresBotones() {

        btnPacientes.setText("Pacientes");
        btnCitas.setText("Citas");
        btnUsuarios.setText("Usuarios");
        btnBitacora.setText("Bitácora");
        jButton5.setText("Cerrar sesión");
    }

    /**
     * Configura los permisos según el rol del usuario.
     */
    private void configurarPermisos() {

    boolean administrador = usuarioActual != null
            && usuarioActual.esAdministrador();

    btnUsuarios.setEnabled(administrador);
    btnBitacora.setEnabled(administrador);
    if (menuTransferencias != null) {
        menuTransferencias.setEnabled(administrador);
    }
    if (menuImportarPacientes != null) {
        menuImportarPacientes.setEnabled(administrador);
        menuExportarPacientes.setEnabled(administrador);
        menuImportarCitas.setEnabled(administrador);
        menuExportarCitas.setEnabled(administrador);
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code.
     * The content of this method is always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        lblBienvenida = new javax.swing.JLabel();
        lblRol = new javax.swing.JLabel();
        lblLogo = new javax.swing.JLabel();
        jToolBar1 = new javax.swing.JToolBar();
        btnPacientes = new javax.swing.JButton();
        btnCitas = new javax.swing.JButton();
        btnUsuarios = new javax.swing.JButton();
        btnBitacora = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(204, 204, 204));

        lblBienvenida.setFont(new java.awt.Font("Liberation Sans", 1, 24));
        lblBienvenida.setForeground(java.awt.Color.BLACK);
        lblBienvenida.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBienvenida.setText("Bienvenido");
        lblBienvenida.setToolTipText("");
        lblBienvenida.setMaximumSize(new java.awt.Dimension(200, 100));

        lblRol.setFont(new java.awt.Font("Liberation Sans", 1, 18));
        lblRol.setForeground(java.awt.Color.BLACK);
        lblRol.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRol.setText("Rol");
        lblRol.setMaximumSize(new java.awt.Dimension(200, 100));

        jToolBar1.setBackground(new java.awt.Color(153, 153, 153));
        jToolBar1.setBorder(
                javax.swing.BorderFactory.createLineBorder(
                        new java.awt.Color(0, 0, 0)
                )
        );
        // Distribuye los cinco botones uniformemente, sin espacios vacíos.
        jToolBar1.setLayout(new java.awt.GridLayout(1, 5, 0, 0));
        jToolBar1.setFloatable(false);

        btnPacientes.setText("Pacientes");
        btnPacientes.setPreferredSize(new java.awt.Dimension(150, 70));
        btnPacientes.setMaximumSize(new java.awt.Dimension(150, 70));
        btnPacientes.addActionListener(this::btnPacientesActionPerformed);
        jToolBar1.add(btnPacientes);

        btnCitas.setText("Citas");
        btnCitas.setPreferredSize(new java.awt.Dimension(150, 70));
        btnCitas.setMaximumSize(new java.awt.Dimension(150, 70));
        btnCitas.addActionListener(this::btnCitasActionPerformed);
        jToolBar1.add(btnCitas);

        btnUsuarios.setText("Usuarios");
        btnUsuarios.setPreferredSize(new java.awt.Dimension(150, 70));
        btnUsuarios.setMaximumSize(new java.awt.Dimension(150, 70));
        btnUsuarios.addActionListener(this::btnUsuariosActionPerformed);
        jToolBar1.add(btnUsuarios);

        btnBitacora.setText("Bitácora");
        btnBitacora.setPreferredSize(new java.awt.Dimension(150, 70));
        btnBitacora.setMaximumSize(new java.awt.Dimension(150, 70));
        btnBitacora.addActionListener(this::btnBitacoraActionPerformed);
        jToolBar1.add(btnBitacora);

        jButton5.setText("Cerrar sesión");
        jButton5.setPreferredSize(new java.awt.Dimension(150, 70));
        jButton5.setMaximumSize(new java.awt.Dimension(150, 70));
        jButton5.addActionListener(this::jButton5ActionPerformed);
        jToolBar1.add(jButton5);

        // Diseño compacto: el contenido se ubica en el centro y la barra
        // de navegación queda anclada al borde inferior de la ventana.
        getContentPane().setLayout(new java.awt.BorderLayout(0, 0));
        JPanel panelContenido = new JPanel();
        panelContenido.setLayout(new javax.swing.BoxLayout(panelContenido, javax.swing.BoxLayout.Y_AXIS));
        panelContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        lblLogo.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        lblBienvenida.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        lblRol.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        panelContenido.add(lblLogo);
        panelContenido.add(javax.swing.Box.createVerticalStrut(8));
        panelContenido.add(lblBienvenida);
        panelContenido.add(javax.swing.Box.createVerticalStrut(4));
        panelContenido.add(lblRol);
        getContentPane().add(panelContenido, java.awt.BorderLayout.CENTER);
        jToolBar1.setPreferredSize(new java.awt.Dimension(800, 74));
        getContentPane().add(jToolBar1, java.awt.BorderLayout.SOUTH);
        pack();
        setSize(800, 370);
        setMinimumSize(new java.awt.Dimension(800, 370));
    }// </editor-fold>

    /**
     * Abre el formulario de pacientes.
     */
    private void btnPacientesActionPerformed(java.awt.event.ActionEvent evt) {

        FrmPaciente formularioPacientes = new FrmPaciente(usuarioActual);
        formularioPacientes.setLocationRelativeTo(this);
        formularioPacientes.setVisible(true);
    }

    /**
     * Acción del botón Cerrar sesión.
     */
    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea cerrar sesión?",
                "Cerrar sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {

            FrmLogin login = new FrmLogin();
            login.setLocationRelativeTo(null);
            login.setVisible(true);

            this.dispose();
        }
    }

    /**
     * Abre el módulo de citas.
     */
    private void btnCitasActionPerformed(java.awt.event.ActionEvent evt) {
        FrmCitas ventanaCitas = new FrmCitas(usuarioActual);
        ventanaCitas.setLocationRelativeTo(null);
        ventanaCitas.setVisible(true);
    }

    /**
     * Abre el módulo de usuarios.
     */
    private void btnUsuariosActionPerformed(java.awt.event.ActionEvent evt) {

        if (usuarioActual == null || !usuarioActual.esAdministrador()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No tiene permisos para acceder a este módulo.",
                    "Acceso denegado",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        FrmAdministracionUsuarios formularioUsuarios
                = new FrmAdministracionUsuarios(usuarioActual);

        formularioUsuarios.setLocationRelativeTo(this);
        formularioUsuarios.setVisible(true);
    }

    /**
     * Abre el módulo de bitácora.
     */
    private void btnBitacoraActionPerformed(java.awt.event.ActionEvent evt) {

    if (usuarioActual == null || !usuarioActual.esAdministrador()) {

        JOptionPane.showMessageDialog(
                this,
                "No tiene permisos para acceder a este módulo.",
                "Acceso denegado",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    FrmBitacora formularioBitacora =
            new FrmBitacora(usuarioActual);

    formularioBitacora.setLocationRelativeTo(this);
    formularioBitacora.setVisible(true);
}

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info :
                    javax.swing.UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

        } catch (ReflectiveOperationException
                | javax.swing.UnsupportedLookAndFeelException ex) {

            logger.log(
                    java.util.logging.Level.SEVERE,
                    null,
                    ex
            );
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(
                () -> new FrmMenuPrincipal().setVisible(true)
        );
    }

    // Variables declaration - do not modify
    private javax.swing.JButton btnBitacora;
    private javax.swing.JButton btnCitas;
    private javax.swing.JButton btnPacientes;
    private javax.swing.JButton btnUsuarios;
    private javax.swing.JButton jButton5;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblRol;
    private javax.swing.JLabel lblLogo;
    // End of variables declaration
}
