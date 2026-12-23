import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * CASO 3 · Archivos de TEXTO: Readers y Writers.
 *
 * Los flujos de bytes (InputStream/OutputStream) mueven bytes.
 * Los flujos de caracteres (Reader/Writer) mueven caracteres y hacen la conversión
 * bytes <-> texto usando una CODIFICACIÓN (UTF-8, ISO-8859-1, windows-1252...).
 *
 *   InputStreamReader  = puente  bytes -> caracteres
 *   OutputStreamWriter = puente  caracteres -> bytes
 *
 * Regla práctica: indica SIEMPRE la codificación. Si no, Java usa la del sistema
 * y un archivo con tildes escrito en Linux puede verse mal en Windows (o al revés).
 *
 * Uso: java -cp bin ArchivosDeTexto
 */
public class ArchivosDeTexto {

    public static void main(String[] args) throws IOException {
        String archivo = "cita_lamport.txt";

        escribirConBufferedWriter(archivo);
        leerLineaPorLinea(archivo);
        contarEstadisticas(archivo);
        escribirConPrintWriter("reporte.txt");
        bitacora("bitacora.log", "Servidor iniciado");
        bitacora("bitacora.log", "Cliente conectado desde 192.168.1.20");
        leerConFileReader("bitacora.log");
    }

    /** FileOutputStream -> OutputStreamWriter (UTF-8) -> BufferedWriter. */
    static void escribirConBufferedWriter(String archivo) throws IOException {
        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            w.write("Un sistema distribuido es aquel");
            w.newLine();                       // salto de línea del sistema (\r\n en Windows, \n en Linux)
            w.write("en el que la falla de una computadora");
            w.newLine();
            w.write("que ni sabías que existía");
            w.newLine();
            w.write("puede dejar tu propia computadora inutilizable. — Leslie Lamport");
            w.newLine();
        }
        System.out.println("[BufferedWriter] escrito " + archivo);
    }

    /** FileInputStream -> InputStreamReader (UTF-8) -> BufferedReader, que permite readLine(). */
    static void leerLineaPorLinea(String archivo) throws IOException {
        System.out.println("\n[BufferedReader] contenido:");
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            int numero = 1;
            // readLine() devuelve la línea SIN el salto de línea, o null al llegar al final
            while ((linea = r.readLine()) != null) {
                System.out.printf("  %2d | %s%n", numero++, linea);
            }
        }
    }

    /** Cuenta líneas, palabras y caracteres (como el comando "wc" de Linux). */
    static void contarEstadisticas(String archivo) throws IOException {
        int lineas = 0, palabras = 0, caracteres = 0;
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = r.readLine()) != null) {
                lineas++;
                caracteres += linea.length();
                String limpia = linea.trim();
                if (!limpia.isEmpty()) palabras += limpia.split("\\s+").length;
            }
        }
        long bytes = new java.io.File(archivo).length();
        System.out.printf("%n[estadísticas] líneas=%d palabras=%d caracteres=%d bytes=%d%n",
                lineas, palabras, caracteres, bytes);
        System.out.println("  (bytes > caracteres: las tildes, la ñ y la raya — ocupan 2 o 3 bytes en UTF-8)");
    }

    /** PrintWriter: permite printf/println en archivos, igual que System.out. */
    static void escribirConPrintWriter(String archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            pw.println("REPORTE DE NODOS");
            pw.println("================");
            String[] nodos = {"nodo-a", "nodo-b", "nodo-c"};
            double[] latencias = {12.5, 48.0, 7.25};
            for (int i = 0; i < nodos.length; i++) {
                pw.printf("%-8s latencia=%6.2f ms%n", nodos[i], latencias[i]);
            }
            // Cuidado: PrintWriter NO lanza IOException; los errores se consultan con checkError().
            if (pw.checkError()) System.out.println("Hubo un error escribiendo " + archivo);
        }
        System.out.println("\n[PrintWriter] escrito " + archivo);
    }

    /** FileWriter en modo append (true) con UTF-8: ideal para bitácoras (logs). */
    static void bitacora(String archivo, String mensaje) throws IOException {
        try (FileWriter fw = new FileWriter(archivo, StandardCharsets.UTF_8, true)) {   // Java 11+
            fw.write(java.time.LocalDateTime.now().withNano(0) + "  " + mensaje + System.lineSeparator());
        }
    }

    /** FileReader: atajo de FileInputStream + InputStreamReader. */
    static void leerConFileReader(String archivo) throws IOException {
        System.out.println("\n[FileReader] " + archivo + " (crece cada vez que ejecutas el programa):");
        try (BufferedReader r = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            r.lines().forEach(l -> System.out.println("  " + l));   // lines(): las líneas como Stream
        }
    }
}
