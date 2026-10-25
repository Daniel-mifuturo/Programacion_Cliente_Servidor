/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.conexion;

/**
 *
 * @author Dereck Sanchez
 */
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase reutilizable para conectarse a MySQL mediante JDBC. Las credenciales se
 * leen de config.properties (cada integrante usa las suyas).
 */
public class Conexion {

    private static final String RUTA_CLASSPATH = "/OtherSources/config.properties";
    private static final String RUTA_ARCHIVO = "src/OtherSources/config.properties";

    private static String ultimoError = "";

    private static Properties cargarConfiguracion() throws IOException {
        Properties p = new Properties();
        try (InputStream in = Conexion.class.getResourceAsStream(RUTA_CLASSPATH)) {
            if (in != null) {
                p.load(in);
                return p;
            }
        }
        // Plan B: leer directamente el archivo desde la carpeta del proyecto
        try (FileInputStream in = new FileInputStream(RUTA_ARCHIVO)) {
            p.load(in);
        }
        return p;
    }

    /**
     * Devuelve una conexion abierta, o null si falla (ver getUltimoError()).
     */
    public static Connection conectar() {
        try {
            Properties p = cargarConfiguracion();
            String url = p.getProperty("db.url");
            String user = p.getProperty("db.user");
            String pass = p.getProperty("db.password", "");
            if (url == null || user == null) {
                ultimoError = "Faltan db.url o db.user en config.properties";
                return null;
            }
            return DriverManager.getConnection(url, user, pass);
        } catch (IOException e) {
            ultimoError = "No se pudo leer config.properties: " + e.getMessage();
        } catch (SQLException e) {
            ultimoError = "No se pudo conectar a MySQL: " + e.getMessage();
        }
        System.out.println(ultimoError);
        return null;
    }

    public static String getUltimoError() {
        return ultimoError;
    }

    /**
     * Prueba rapida: abre y cierra una conexion.
     */
    public static boolean probarConexion() {
        try (Connection con = conectar()) {
            return con != null;
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            return false;
        }
    }
}
