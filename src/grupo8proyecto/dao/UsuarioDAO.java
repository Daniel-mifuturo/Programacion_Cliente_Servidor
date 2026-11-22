package grupo8proyecto.dao;

import grupo8proyecto.conexion.Conexion;
import grupo8proyecto.excepciones.UsuarioInactivoException;
import grupo8proyecto.modelo.Usuario;
import grupo8proyecto.seguridad.HashUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla usuarios (Módulo 3: usuarios, roles y bitácora).
 *
 * Reglas:
 * - Todas las consultas usan PreparedStatement y try-with-resources.
 * - Cada método abre su propia conexión (no hay conexión global).
 * - Los errores se lanzan como SQLException para que la ventana muestre el mensaje.
 * - Las contraseñas se guardan con SHA-256 + salt (ver HashUtil).
 *
 * @author daniel, Derek Salas
 */
public class UsuarioDAO {

    /** Columnas públicas: nunca se seleccionan contrasena ni salt para las ventanas. */
    private static final String COLUMNAS
            = "id, nombre_completo, telefono, dato_adicional, correo, rol, activo, fecha_registro";

    private Connection abrirConexion() throws SQLException {
        Connection con = Conexion.conectar();
        if (con == null) {
            throw new SQLException(Conexion.getUltimoError(), "08001");
        }
        return con;
    }

    private Usuario leerUsuario(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("dato_adicional"),
                rs.getString("correo"),
                rs.getString("rol"),
                rs.getBoolean("activo"),
                fecha == null ? null : fecha.toLocalDateTime());
    }

    // ===================== LOGIN =====================

    /**
     * Valida correo y contraseña.
     *
     * @return el usuario autenticado, o null si el correo o la contraseña son incorrectos.
     * @throws UsuarioInactivoException si la contraseña es correcta pero la cuenta está desactivada.
     */
    public Usuario autenticar(String correo, String contrasena)
            throws SQLException, UsuarioInactivoException {
        String sql = "SELECT " + COLUMNAS + ", contrasena, salt FROM usuarios WHERE correo = ?";
        Usuario usuario;
        boolean migrarClaveVieja = false;

        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String hashGuardado = rs.getString("contrasena");
                String salt = rs.getString("salt");

                boolean correcta;
                if (salt == null || salt.isEmpty()) {
                    // Usuarios del primer avance que todavía tienen la clave en texto plano:
                    // se aceptan una vez y se cifran de inmediato.
                    correcta = contrasena.equals(hashGuardado);
                    migrarClaveVieja = correcta;
                } else {
                    correcta = HashUtil.verificar(contrasena, salt, hashGuardado);
                }
                if (!correcta) {
                    return null;
                }
                usuario = leerUsuario(rs);
            }
        }

        if (migrarClaveVieja) {
            guardarContrasena(usuario.getCorreo(), contrasena);
        }
        if (!usuario.isActivo()) {
            throw new UsuarioInactivoException(usuario.getCorreo());
        }
        return usuario;
    }

    // ===================== REGISTRO =====================

    public boolean existeCorreo(String correo) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE correo = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Correo usado por otro usuario distinto al indicado (para modificar datos). */
    public boolean existeCorreoEnOtroUsuario(String correo, int idUsuario) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE correo = ? AND id <> ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Registra un usuario nuevo con rol USUARIO y la contraseña cifrada. */
    public boolean registrarUsuario(Usuario u, String contrasena) throws SQLException {
        String sql = "INSERT INTO usuarios "
                + "(nombre_completo, telefono, dato_adicional, correo, contrasena, salt, rol, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String salt = HashUtil.generarSalt();
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombreCompleto());
            ps.setString(2, u.getTelefono());
            ps.setString(3, vacioANull(u.getDatoAdicional()));
            ps.setString(4, u.getCorreo());
            ps.setString(5, HashUtil.hashear(contrasena, salt));
            ps.setString(6, salt);
            ps.setString(7, u.getRol() == null ? Usuario.ROL_USUARIO : u.getRol());
            ps.setBoolean(8, u.isActivo());
            return ps.executeUpdate() == 1;
        }
    }

    // ===================== RECUPERACIÓN =====================

    /** Guarda una contraseña nueva con un salt nuevo. */
    public boolean guardarContrasena(String correo, String contrasena) throws SQLException {
        String sql = "UPDATE usuarios SET contrasena = ?, salt = ? WHERE correo = ?";
        String salt = HashUtil.generarSalt();
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, HashUtil.hashear(contrasena, salt));
            ps.setString(2, salt);
            ps.setString(3, correo);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Genera una contraseña temporal, la guarda cifrada y la devuelve
     * para mostrarla en pantalla. Devuelve null si el correo no existe.
     */
    public String restablecerContrasena(String correo) throws SQLException {
        if (!existeCorreo(correo)) {
            return null;
        }
        String temporal = HashUtil.generarContrasenaTemporal(10);
        return guardarContrasena(correo, temporal) ? temporal : null;
    }

    // ===================== ADMINISTRACIÓN =====================

    public List<Usuario> listar() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuarios ORDER BY nombre_completo";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leerUsuario(rs));
            }
        }
        return lista;
    }

    /** Busca por parte del nombre o del correo. */
    public List<Usuario> buscar(String texto) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuarios "
                + "WHERE nombre_completo LIKE ? OR correo LIKE ? ORDER BY nombre_completo";
        String patron = "%" + texto + "%";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerUsuario(rs));
                }
            }
        }
        return lista;
    }

    /** Modifica nombre, teléfono, dato adicional, correo, rol y estado. */
    public boolean actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuarios SET nombre_completo = ?, telefono = ?, dato_adicional = ?, "
                + "correo = ?, rol = ?, activo = ? WHERE id = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombreCompleto());
            ps.setString(2, u.getTelefono());
            ps.setString(3, vacioANull(u.getDatoAdicional()));
            ps.setString(4, u.getCorreo());
            ps.setString(5, u.getRol());
            ps.setBoolean(6, u.isActivo());
            ps.setInt(7, u.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean cambiarRol(int idUsuario, String rol) throws SQLException {
        String sql = "UPDATE usuarios SET rol = ? WHERE id = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rol);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean cambiarEstado(int idUsuario, boolean activo) throws SQLException {
        String sql = "UPDATE usuarios SET activo = ? WHERE id = ?";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() == 1;
        }
    }

    /** Sirve para no dejar el sistema sin ningún administrador activo. */
    public int contarAdministradoresActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE rol = ? AND activo = TRUE";
        try (Connection con = abrirConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Usuario.ROL_ADMINISTRADOR);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static String vacioANull(String texto) {
        return texto == null || texto.trim().isEmpty() ? null : texto.trim();
    }
}
