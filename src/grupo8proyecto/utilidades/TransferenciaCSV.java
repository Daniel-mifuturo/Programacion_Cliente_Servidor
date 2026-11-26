package grupo8proyecto.utilidades;

import grupo8proyecto.dao.CitaDAO;
import grupo8proyecto.modelo.Cita;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/** Exportación e importación CSV de citas. */
public final class TransferenciaCSV {
    private TransferenciaCSV() {}
    public static int exportarCitas(File archivo, List<Cita> citas) throws IOException {
        List<String[]> filas=new ArrayList<>();
        for(Cita c:citas) filas.add(new String[]{String.valueOf(c.getIdCita()), c.getIdentificacionPaciente(), c.getNombrePaciente(), c.getFecha().toString(), c.getHora().toString(), c.getMotivo(), c.getEstado()});
        return ExportadorCSV.exportar(archivo,new String[]{"ID Cita","Identificacion paciente","Nombre paciente","Fecha","Hora","Motivo","Estado"},filas);
    }
    public static int importarCitas(File archivo,CitaDAO dao) throws Exception {
        List<List<String>> rows=leerCSV(archivo); if(rows.size()<2)return 0; int count=0;
        for(int i=1;i<rows.size();i++){ List<String> r=rows.get(i); if(r.size()<7) throw new IOException("Fila CSV incompleta ("+(i+1)+").");
            String ident=r.get(1).trim(); if(ident.isEmpty())continue; int id=dao.buscarIdPaciente(ident); if(id<=0)continue;
            java.time.LocalDate fecha=java.time.LocalDate.parse(r.get(3).trim()); java.time.LocalTime hora=java.time.LocalTime.parse(r.get(4).trim());
            String estado=r.get(6).trim(); if(estado.isEmpty())estado="Programada";
            if(!dao.horarioOcupado(fecha,hora,0)&&!dao.pacienteTieneCitaEseDia(id,fecha,0)){ dao.insertar(new Cita(id,fecha,hora,r.get(5),estado)); count++; }
        } return count;
    }
    private static List<List<String>> leerCSV(File f)throws IOException {
        String content=Files.readString(f.toPath(),StandardCharsets.UTF_8).replace("\uFEFF",""); List<List<String>> rows=new ArrayList<>(); List<String> row=new ArrayList<>(); StringBuilder cell=new StringBuilder(); boolean q=false;
        for(int i=0;i<content.length();i++){char c=content.charAt(i); if(c=='\"'){if(q&&i+1<content.length()&&content.charAt(i+1)=='\"'){cell.append('\"');i++;}else q=!q;} else if(c==','&&!q){row.add(cell.toString());cell.setLength(0);} else if((c=='\n'||c=='\r')&&!q){if(c=='\r'&&i+1<content.length()&&content.charAt(i+1)=='\n')i++;row.add(cell.toString());cell.setLength(0);if(!(row.size()==1&&row.get(0).isBlank()))rows.add(row);row=new ArrayList<>();}else cell.append(c);}
        if(q)throw new IOException("Comillas sin cerrar en CSV."); if(cell.length()>0||!row.isEmpty()){row.add(cell.toString());rows.add(row);} return rows;
    }
}
