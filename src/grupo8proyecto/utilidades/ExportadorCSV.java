package grupo8proyecto.utilidades;

import grupo8proyecto.modelo.Paciente;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Genera archivos CSV (valores separados por comas).
 *
 * - La primera fila siempre contiene los encabezados.
 * - Los valores con comas, comillas o saltos de linea se encierran entre
 *   comillas dobles y las comillas internas se duplican (formato RFC 4180).
 * - Se escribe en UTF-8 con BOM para que Excel muestre bien las tildes.
 *
 * Esta clase no toca la base de datos ni la interfaz: recibe los datos ya
 * consultados y solo escribe el archivo. Por eso se puede llamar desde el
 * doInBackground() de un SwingWorker sin congelar la ventana.
 *
 * @author Dereck Sanchez
 */
public final class ExportadorCSV {

    private static final String SEPARADOR = ",";
    private static final String SALTO_LINEA = "\r\n";
    private static final char BOM_UTF8 = '﻿';

    /** Encabezados del listado de pacientes. */
    public static final String[] ENCABEZADOS_PACIENTES = {
        "ID", "Identificacion", "Nombre", "Telefono", "Correo", "Fecha de nacimiento"
    };

    private ExportadorCSV() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Exporta la lista de pacientes al archivo indicado.
     *
     * @return cantidad de pacientes escritos (sin contar el encabezado)
     */
    public static int exportarPacientes(File archivo, List<Paciente> pacientes)
            throws IOException {

        List<String[]> filas = new ArrayList<>(pacientes.size());
        for (Paciente p : pacientes) {
            filas.add(new String[]{
                String.valueOf(p.getIdPaciente()),
                p.getIdentificacion(),
                p.getNombre(),
                p.getTelefono(),
                p.getCorreo(),
                p.getFechaNacimiento()
            });
        }
        return exportar(archivo, ENCABEZADOS_PACIENTES, filas);
    }

    /**
     * Metodo general: escribe cualquier listado en formato CSV.
     *
     * @return cantidad de filas de datos escritas
     */
    public static int exportar(File archivo, String[] encabezados, List<String[]> filas)
            throws IOException {

        if (archivo == null) {
            throw new IOException("No se indico el archivo de destino.");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                archivo.toPath(), StandardCharsets.UTF_8)) {

            writer.write(BOM_UTF8);
            escribirFila(writer, encabezados);

            for (String[] fila : filas) {
                escribirFila(writer, fila);
            }
        }
        return filas.size();
    }

    /** Agrega la extension .csv si el usuario no la escribio. */
    public static File asegurarExtension(File archivo) {
        if (archivo.getName().toLowerCase().endsWith(".csv")) {
            return archivo;
        }
        return new File(archivo.getParentFile(), archivo.getName() + ".csv");
    }

    // ===================== METODOS PRIVADOS =====================

    private static void escribirFila(BufferedWriter writer, String[] valores)
            throws IOException {

        for (int i = 0; i < valores.length; i++) {
            if (i > 0) {
                writer.write(SEPARADOR);
            }
            writer.write(escapar(valores[i]));
        }
        writer.write(SALTO_LINEA);
    }

    /** Encierra el valor entre comillas solo cuando hace falta. */
    static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        boolean necesitaComillas = valor.contains(SEPARADOR)
                || valor.contains("\"")
                || valor.contains("\n")
                || valor.contains("\r");

        if (!necesitaComillas) {
            return valor;
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
