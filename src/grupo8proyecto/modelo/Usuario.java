package grupo8proyecto.modelo;

import java.time.LocalDateTime;

/**
 * Usuario del sistema (tabla usuarios).
 *
 * No guarda la contraseña, el hash ni el salt: esos datos solo se manejan
 * dentro de UsuarioDAO y nunca llegan a las ventanas.
 *
 * @author daniel, Derek Salas
 */
public class Usuario {

    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ROL_USUARIO = "USUARIO";

    private int id;
    private String nombreCompleto;
    private String telefono;
    private String datoAdicional;
    private String correo;
    private String rol;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    public Usuario() {
        this.rol = ROL_USUARIO;
        this.activo = true;
    }

    public Usuario(int id, String nombreCompleto, String telefono, String datoAdicional,
            String correo, String rol, boolean activo, LocalDateTime fechaRegistro) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.datoAdicional = datoAdicional;
        this.correo = correo;
        this.rol = rol;
        this.activo = activo;
        this.fechaRegistro = fechaRegistro;
    }

    public boolean esAdministrador() {
        return ROL_ADMINISTRADOR.equalsIgnoreCase(rol);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDatoAdicional() {
        return datoAdicional;
    }

    public void setDatoAdicional(String datoAdicional) {
        this.datoAdicional = datoAdicional;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + correo + ")";
    }
}
