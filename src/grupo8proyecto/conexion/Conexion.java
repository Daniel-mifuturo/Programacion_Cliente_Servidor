package grupo8proyecto.conexion;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexion JDBC centralizada del sistema.
 *
 * Reglas del proyecto:
 * - La configuracion (url, usuario, clave) se lee UNA sola vez de
 *   config.properties y se reutiliza.
 * - NO se guarda una conexion global: cada llamada a {@link #conectar()}
 *   abre una conexion NUEVA. Cada DAO la cierra con try-with-resources,
 *   y cada hilo (SwingWorker) obtiene la suya, por lo que nunca se comparte
 *   una conexion entre hilos.
 * - El driver MySQL Connector/J esta incluido en la carpeta lib/ del proyecto.
 *
 * @author Dereck Sanchez
 */
public final class Conexion {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final String RUTA_CLASSPATH =
            "/OtherSources/config.properties";

    private static final String RUTA_ARCHIVO =
            "src/OtherSources/config.properties";

    /**
     * Configuracion leida una sola vez. Es "volatile" para que todos los
     * hilos vean el mismo objeto ya cargado. Solo se guardan los datos de
     * configuracion, nunca la conexion.
     */
    private static volatile Properties configuracion;

    private Conexion() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Abre una conexion nueva con MySQL.
     * Quien la usa debe cerrarla (try-with-resources).
     */
    public static Connection conectar() throws SQLException {
        verificarDriver();

        Properties propiedades = obtenerConfiguracion();

        String url = propiedades.getProperty("db.url");
        String usuario = propiedades.getProperty("db.user");
        String password = propiedades.getProperty("db.password", "");

        if (url == null || url.trim().isEmpty()
                || usuario == null || usuario.trim().isEmpty()) {
            throw new SQLException(
                    "Faltan db.url o db.user en config.properties.");
        }

        return DriverManager.getConnection(url.trim(), usuario.trim(), password);
    }

    /** Mismo comportamiento que {@link #conectar()}, con el nombre usado en la guia. */
    public static Connection getConnection() throws SQLException {
        return conectar();
    }

    /** Devuelve true si se pudo abrir (y cerrar) una conexion de prueba. */
    public static boolean probarConexion() {
        try (Connection con = conectar()) {
            return con != null && con.isValid(2);
        } catch (SQLException e) {
            System.err.println("Error de conexion: " + e.getMessage());
            return false;
        }
    }

    // ===================== METODOS PRIVADOS =====================

    /** Confirma que Connector/J este en el classpath y da un mensaje claro si no. */
    private static void verificarDriver() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "No se encontro el driver MySQL Connector/J.\n"
                    + "Verifique que lib/mysql-connector-j-8.4.0.jar este en "
                    + "las librerias del proyecto.", e);
        }
    }

    /** Carga config.properties la primera vez y luego reutiliza lo leido. */
    private static Properties obtenerConfiguracion() throws SQLException {
        Properties actual = configuracion;
        if (actual == null) {
            synchronized (Conexion.class) {
                actual = configuracion;
                if (actual == null) {
                    try {
                        actual = cargarConfiguracion();
                    } catch (IOException e) {
                        throw new SQLException(
                                "No se pudo leer el archivo config.properties.", e);
                    }
                    configuracion = actual;
                }
            }
        }
        return actual;
    }

    private static Properties cargarConfiguracion() throws IOException {
        Properties propiedades = new Properties();

        // Primera opcion: desde el classpath (funciona en NetBeans y en el .jar).
        InputStream recurso = Conexion.class.getResourceAsStream(RUTA_CLASSPATH);
        if (recurso != null) {
            try (InputStream in = recurso) {
                propiedades.load(in);
            }
            return propiedades;
        }

        // Segunda opcion: desde la carpeta del proyecto.
        try (FileInputStream in = new FileInputStream(RUTA_ARCHIVO)) {
            propiedades.load(in);
        }
        return propiedades;
    }
}
