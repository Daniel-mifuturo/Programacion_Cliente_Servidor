package grupo8proyecto.utilidades;

import grupo8proyecto.dao.BitacoraAccesoDAO;
import grupo8proyecto.modelo.BitacoraAcceso;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;

/** Herramientas de respaldo CSV y DAT para la bitácora de acceso. */
public final class TransferenciaBitacora {
    private static final int MAGIC=0x444C4247; // DLBG
    private static final int VERSION=1;
    private TransferenciaBitacora(){}

    public static int exportarCSV(File f,List<BitacoraAcceso> lista)throws IOException{
        List<String[]> filas=new ArrayList<>();
        for(BitacoraAcceso b:lista) filas.add(new String[]{String.valueOf(b.getIdBitacora()),b.getCorreo(),b.getResultado(),b.getFechaHora().toString()});
        return ExportadorCSV.exportar(f,new String[]{"ID","Correo","Resultado","Fecha y hora"},filas);
    }
    public static int importarCSV(File f,BitacoraAccesoDAO dao)throws Exception{
        List<List<String>> rows=leerCSV(f);int n=0;
        for(int i=1;i<rows.size();i++){List<String> r=rows.get(i);if(r.size()<4)throw new IOException("Fila CSV incompleta: "+(i+1));
            String correo=r.get(1).trim(),resultado=r.get(2).trim(); if(correo.isEmpty()||resultado.isEmpty())continue;
            LocalDateTime fecha=LocalDateTime.parse(r.get(3).trim()); dao.importarRegistro(new BitacoraAcceso(0,correo,resultado,fecha));n++;}
        return n;
    }
    public static void exportarDAT(File f,List<BitacoraAcceso> lista)throws IOException{
        try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(f)))){out.writeInt(MAGIC);out.writeInt(VERSION);out.writeInt(lista.size());
            for(BitacoraAcceso b:lista){out.writeUTF(b.getCorreo()==null?"":b.getCorreo());out.writeUTF(b.getResultado()==null?"":b.getResultado());out.writeUTF(b.getFechaHora().toString());}}
    }
    public static int importarDAT(File f,BitacoraAccesoDAO dao)throws Exception{
        int n=0;try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(f)))){if(in.readInt()!=MAGIC||in.readInt()!=VERSION)throw new IOException("DAT de bitácora no compatible.");int total=in.readInt();if(total<0||total>100000)throw new IOException("Cantidad inválida.");
            for(int i=0;i<total;i++){String correo=in.readUTF(),resultado=in.readUTF();LocalDateTime fecha=LocalDateTime.parse(in.readUTF());dao.importarRegistro(new BitacoraAcceso(0,correo,resultado,fecha));n++;}}return n;
    }
    private static List<List<String>> leerCSV(File f)throws IOException{
        String c=Files.readString(f.toPath(),StandardCharsets.UTF_8).replace("\uFEFF","");List<List<String>> rows=new ArrayList<>();List<String> row=new ArrayList<>();StringBuilder cell=new StringBuilder();boolean q=false;
        for(int i=0;i<c.length();i++){char ch=c.charAt(i);if(ch=='"'){if(q&&i+1<c.length()&&c.charAt(i+1)=='"'){cell.append('"');i++;}else q=!q;}else if(ch==','&&!q){row.add(cell.toString());cell.setLength(0);}else if((ch=='\n'||ch=='\r')&&!q){if(ch=='\r'&&i+1<c.length()&&c.charAt(i+1)=='\n')i++;row.add(cell.toString());cell.setLength(0);if(!(row.size()==1&&row.get(0).isBlank()))rows.add(row);row=new ArrayList<>();}else cell.append(ch);}
        if(q)throw new IOException("Comillas CSV sin cerrar.");if(cell.length()>0||!row.isEmpty()){row.add(cell.toString());rows.add(row);}return rows;
    }
}
