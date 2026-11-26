package grupo8proyecto.utilidades;

import grupo8proyecto.dao.CitaDAO;
import grupo8proyecto.dao.PacienteDAO;
import grupo8proyecto.modelo.Cita;
import grupo8proyecto.modelo.Paciente;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Exporta/importa respaldos DAT de pacientes y citas usando Java 17,
 * flujos de datos y un formato binario sencillo propio del proyecto.
 */
public final class TransferenciaDAT {
    private static final int MAGIC = 0x444C4D31; // DLM1
    private static final int VERSION = 1;
    private TransferenciaDAT() {}

    public static void exportarPacientes(File archivo, List<Paciente> pacientes) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(archivo)))) {
            out.writeInt(MAGIC); out.writeInt(VERSION); out.writeInt(pacientes.size());
            for (Paciente p : pacientes) {
                escribir(out, p.getIdentificacion()); escribir(out, p.getNombre());
                escribir(out, p.getTelefono()); escribir(out, p.getCorreo());
                escribir(out, p.getFechaNacimiento());
            }
        }
    }

    public static int importarPacientes(File archivo, PacienteDAO dao) throws IOException, Exception {
        int importados = 0;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(archivo)))) {
            validarCabecera(in);
            int n = in.readInt();
            if (n < 0 || n > 100000) throw new IOException("Cantidad de registros DAT no válida.");
            for (int i=0;i<n;i++) {
                Paciente p = new Paciente(0, leer(in), leer(in), leer(in), leer(in), leer(in));
                if (!p.getIdentificacion().isBlank() && !dao.existeIdentificacion(p.getIdentificacion())) {
                    dao.registrar(p); importados++;
                }
            }
        }
        return importados;
    }

    public static void exportarCitas(File archivo, List<Cita> citas) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(archivo)))) {
            out.writeInt(MAGIC); out.writeInt(VERSION); out.writeInt(citas.size());
            for (Cita c : citas) {
                escribir(out, c.getIdentificacionPaciente());
                escribir(out, c.getFecha().toString()); escribir(out, c.getHora().toString());
                escribir(out, c.getMotivo()); escribir(out, c.getEstado());
            }
        }
    }

    public static int importarCitas(File archivo, CitaDAO citaDAO) throws IOException, Exception {
        int importados=0;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(archivo)))) {
            validarCabecera(in);
            int n=in.readInt(); if(n<0||n>100000) throw new IOException("Cantidad de registros DAT no válida.");
            for(int i=0;i<n;i++) {
                String identificacion=leer(in); LocalDate fecha=LocalDate.parse(leer(in));
                LocalTime hora=LocalTime.parse(leer(in)); String motivo=leer(in); String estado=leer(in);
                int id=citaDAO.buscarIdPaciente(identificacion);
                if(id>0) {
                    Cita c=new Cita(id,fecha,hora,motivo,estado);
                    if(!citaDAO.horarioOcupado(fecha,hora,0) && !citaDAO.pacienteTieneCitaEseDia(id,fecha,0)) {
                        citaDAO.insertar(c); importados++;
                    }
                }
            }
        } catch (RuntimeException ex) { throw new IOException("El DAT de citas contiene datos inválidos.",ex); }
        return importados;
    }

    private static void validarCabecera(DataInputStream in) throws IOException {
        if(in.readInt()!=MAGIC || in.readInt()!=VERSION) throw new IOException("El archivo no es un DAT DLM compatible.");
    }
    private static void escribir(DataOutputStream out,String s)throws IOException {out.writeUTF(s==null?"":s);}
    private static String leer(DataInputStream in)throws IOException{return in.readUTF();}
}
