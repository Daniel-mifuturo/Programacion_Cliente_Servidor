package grupo8proyecto.modelo;

import java.time.LocalDateTime;

/**
 * Registro de un intento de inicio de sesión (tabla bitacora_accesos).
 *
 * @author Derek Salas
 */
public class BitacoraAcceso {

    public static final String EXITOSO = "EXITOSO";
    public static final String FALLIDO = "FALLIDO";
    public static final String INACTIVO = "INACTIVO";

    private int idBitacora;
    private String correo;
    private String resultado;
    private LocalDateTime fechaHora;

    public BitacoraAcceso() {
    }

    public BitacoraAcceso(int idBitacora, String correo, String resultado, LocalDateTime fechaHora) {
        this.idBitacora = idBitacora;
        this.correo = correo;
        this.resultado = resultado;
        this.fechaHora = fechaHora;
    }

    public int getIdBitacora() {
        return idBitacora;
    }

    public void setIdBitacora(int idBitacora) {
        this.idBitacora = idBitacora;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
}
