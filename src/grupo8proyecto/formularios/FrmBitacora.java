package grupo8proyecto.formularios;

import grupo8proyecto.dao.BitacoraAccesoDAO;
import grupo8proyecto.dao.ErroresBD;
import grupo8proyecto.modelo.BitacoraAcceso;
import grupo8proyecto.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.io.File;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import grupo8proyecto.utilidades.TransferenciaBitacora;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Consulta de la bitácora de accesos (solo ADMINISTRADOR).
 *
 * Muestra todos los intentos de inicio de sesión: exitosos, fallidos y
 * de cuentas desactivadas, con su fecha y hora.
 *
 * @author Derek Salas
 */
public class FrmBitacora extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String TODOS = "TODOS";

    private final BitacoraAccesoDAO dao = new BitacoraAccesoDAO();
    private final Usuario usuarioActual;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Correo", "Resultado", "Fecha y hora"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtCorreo = new JTextField(18);
    private final JComboBox<String> cmbResultado = new JComboBox<>(new String[]{
        TODOS, BitacoraAcceso.EXITOSO, BitacoraAcceso.FALLIDO, BitacoraAcceso.INACTIVO});
    private final JLabel lblTotal = new JLabel(" ");

    public FrmBitacora(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;

        setTitle("Bitácora de accesos - Clínica Odontológica DLM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 480);
        setLocationRelativeTo(null);
        configurarMenuArchivo();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Mostrar todo");
        filtros.add(new JLabel("Correo:"));
        filtros.add(txtCorreo);
        filtros.add(new JLabel("Resultado:"));
        filtros.add(cmbResultado);
        filtros.add(btnBuscar);
        filtros.add(btnTodos);

        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel inferior = new JPanel(new BorderLayout());
        JButton btnCerrar = new JButton("Salir");
        inferior.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        inferior.add(lblTotal, BorderLayout.WEST);
        inferior.add(btnCerrar, BorderLayout.EAST);

        add(filtros, BorderLayout.NORTH);
        grupo8proyecto.utilidades.EstiloBotones.aplicar(this);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> cargar());
        txtCorreo.addActionListener(e -> cargar());
        btnTodos.addActionListener(e -> {
            txtCorreo.setText("");
            cmbResultado.setSelectedItem(TODOS);
            cargar();
        });
        btnCerrar.addActionListener(e -> dispose());

        if (tienePermiso()) {
            cargar();
        }
    }

    private void configurarMenuArchivo() {
        JMenuBar barra=new JMenuBar(); JMenu archivo=new JMenu("Archivo"); JMenu datos=new JMenu("Importar / Exportar");
        JMenuItem expCsv=new JMenuItem("Exportar bitácora CSV..."); JMenuItem impCsv=new JMenuItem("Importar bitácora CSV...");
        JMenuItem expDat=new JMenuItem("Exportar bitácora DAT..."); JMenuItem impDat=new JMenuItem("Importar bitácora DAT..."); JMenuItem salir=new JMenuItem("Salir");
        expCsv.addActionListener(e->transferirBitacora("CSV",true)); impCsv.addActionListener(e->transferirBitacora("CSV",false));
        expDat.addActionListener(e->transferirBitacora("DAT",true)); impDat.addActionListener(e->transferirBitacora("DAT",false)); salir.addActionListener(e->dispose());
        datos.add(expCsv);datos.add(impCsv);datos.addSeparator();datos.add(expDat);datos.add(impDat);archivo.add(datos);archivo.addSeparator();archivo.add(salir);barra.add(archivo);setJMenuBar(barra);
    }
    private void transferirBitacora(String formato,boolean exportar){
        JFileChooser chooser=new JFileChooser();String ext=formato.toLowerCase();chooser.setDialogTitle((exportar?"Guardar":"Seleccionar")+" bitácora "+formato);chooser.setFileFilter(new FileNameExtensionFilter("Archivo "+formato+" (*."+ext+")",ext));
        int r=exportar?chooser.showSaveDialog(this):chooser.showOpenDialog(this);if(r!=JFileChooser.APPROVE_OPTION)return;File f=chooser.getSelectedFile();if(exportar&&!f.getName().toLowerCase().endsWith("."+ext))f=new File(f.getParentFile(),f.getName()+"."+ext);
        final File archivo=f; new SwingWorker<Integer,Void>(){protected Integer doInBackground()throws Exception{if(exportar){List<BitacoraAcceso> registros=dao.consultar("",null);if(formato.equals("CSV"))return TransferenciaBitacora.exportarCSV(archivo,registros);TransferenciaBitacora.exportarDAT(archivo,registros);return registros.size();}return formato.equals("CSV")?TransferenciaBitacora.importarCSV(archivo,dao):TransferenciaBitacora.importarDAT(archivo,dao);}
        protected void done(){try{JOptionPane.showMessageDialog(FrmBitacora.this,get()+" registro(s) "+(exportar?"exportado(s)":"importado(s)"));if(!exportar)cargar();}catch(Exception ex){JOptionPane.showMessageDialog(FrmBitacora.this,"Error: "+ex.getMessage(),"Transferencia",JOptionPane.ERROR_MESSAGE);}}}.execute();
    }

    private boolean tienePermiso() {
        return usuarioActual != null && usuarioActual.esAdministrador();
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible && !tienePermiso()) {
            JOptionPane.showMessageDialog(null,
                    "No tiene permisos para consultar la bitácora. Esta opción es solo para administradores.",
                    "Acceso restringido", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        super.setVisible(visible);
    }

    /** Consulta la bitácora en segundo plano. */
    private void cargar() {
        String correo = txtCorreo.getText().trim();
        String seleccionado = (String) cmbResultado.getSelectedItem();
        String resultado = TODOS.equals(seleccionado) ? null : seleccionado;
        lblTotal.setText("Consultando bitácora...");

        new SwingWorker<List<BitacoraAcceso>, Void>() {
            @Override
            protected List<BitacoraAcceso> doInBackground() throws Exception {
                return dao.consultar(correo, resultado);
            }

            @Override
            protected void done() {
                try {
                    List<BitacoraAcceso> registros = get();
                    modelo.setRowCount(0);
                    for (BitacoraAcceso b : registros) {
                        modelo.addRow(new Object[]{
                            b.getIdBitacora(), b.getCorreo(), b.getResultado(), b.getFechaHora().format(FORMATO)});
                    }
                    lblTotal.setText(registros.size() + " intento(s) de inicio de sesión");
                } catch (ExecutionException ex) {
                    lblTotal.setText(" ");
                    Throwable causa = ex.getCause();
                    String mensaje = causa instanceof SQLException sql ? ErroresBD.mensaje(sql) : String.valueOf(causa);
                    JOptionPane.showMessageDialog(FrmBitacora.this, mensaje,
                            "Error de base de datos", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
