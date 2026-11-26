package grupo8proyecto.utilidades;

import grupo8proyecto.dao.PacienteDAO;
import grupo8proyecto.modelo.Paciente;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Importa CSV de pacientes (encabezado compatible con ExportadorCSV). */
public final class ImportadorCSV {
    private ImportadorCSV(){}
    public static int importarPacientes(File file, PacienteDAO dao) throws Exception {
        int total=0;
        try(BufferedReader br=new BufferedReader(new InputStreamReader(new FileInputStream(file),StandardCharsets.UTF_8))) {
            String header=br.readLine(); if(header==null) return 0;
            header=header.replace("\uFEFF","");
            String line;
            while((line=br.readLine())!=null) {
                if(line.isBlank()) continue;
                List<String> row=parse(line);
                if(row.size()<6) throw new IOException("Fila CSV incompleta: "+line);
                String identificacion=row.get(1).trim();
                if(identificacion.isEmpty()) continue;
                Paciente p=new Paciente(0,identificacion,row.get(2).trim(),row.get(3).trim(),
                    row.get(4).trim(),row.get(5).trim());
                if(!dao.existeIdentificacion(identificacion)) { dao.registrar(p); total++; }
            }
        }
        return total;
    }
    private static List<String> parse(String line) throws IOException {
        List<String> r=new ArrayList<>(); StringBuilder b=new StringBuilder(); boolean quoted=false;
        for(int i=0;i<line.length();i++){char c=line.charAt(i);
            if(c=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){b.append('"');i++;}else quoted=!quoted;}
            else if(c==','&&!quoted){r.add(b.toString());b.setLength(0);}else b.append(c);}
        if(quoted)throw new IOException("Comillas sin cerrar en CSV.");
        r.add(b.toString());return r;
    }
}
