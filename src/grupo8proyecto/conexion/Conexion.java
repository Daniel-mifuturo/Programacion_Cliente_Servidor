/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package grupo8proyecto.conexion;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author Dereck Sanchez
 */


public class Conexion {

    private static final String RUTA_CLASSPATH =
            "/OtherSources/config.properties";

    private static final String RUTA_ARCHIVO =
            "src/OtherSources/config.properties";

    private Conexion() {
        // Evita instanciar esta clase.
    }

    private static Properties cargarConfiguracion()
            throws IOException {

        Properties propiedades = new Properties();

        // Primera opción: cargar desde el classpath.
        InputStream recurso =
                Conexion.class.getResourceAsStream(RUTA_CLASSPATH);

        if (recurso != null) {
            try (InputStream in = recurso) {
                propiedades.load(in);
            }
            return propiedades;
        }

        // Segunda opción: cargar desde la carpeta del proyecto.
        try (FileInputStream in =
                new FileInputStream(RUTA_ARCHIVO)) {

            propiedades.load(in);
        }

        return propiedades;
    }

    public static Connection conectar() throws SQLException {

        try {
            Properties propiedades = cargarConfiguracion();

            String url = propiedades.getProperty("db.url");
            String usuario = propiedades.getProperty("db.user");
            String password =
                    propiedades.getProperty("db.password", "");

            // Validar configuración.
            if (url == null || url.trim().isEmpty()
                    || usuario == null || usuario.trim().isEmpty()) {

                throw new SQLException(
                        "Faltan db.url o db.user en config.properties."
                );
            }

            // Crear una conexión independiente.
            return DriverManager.getConnection(
                    url.trim(),
                    usuario.trim(),
                    password
            );

        } catch (IOException e) {

            throw new SQLException(
                    "No se pudo leer el archivo config.properties.",
                    e
            );
        }
    }

    public static boolean probarConexion() {

        try (Connection con = conectar()) {

            return con != null && !con.isClosed();

        } catch (SQLException e) {

            System.err.println(
                    "Error de conexión: " + e.getMessage()
            );

            return false;
        }
    }
}
