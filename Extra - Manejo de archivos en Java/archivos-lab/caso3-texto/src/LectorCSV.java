import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * CASO 3 · Leer y procesar un archivo CSV (valores separados por comas).
 *
 * Caso típico: un archivo de texto con una fila por registro.
 * 1) Se crea notas.csv con datos de ejemplo.
 * 2) Se lee línea por línea, se separa cada campo y se convierte al tipo correcto.
 * 3) Las líneas con errores se reportan sin detener el programa.
 * 4) Se escribe un archivo de salida con los resultados.
 *
 * Uso: java -cp bin LectorCSV
 */
public class LectorCSV {

    /** Un registro del archivo. "record" (Java 16+) crea constructor, getters, equals y toString. */
    record Nota(String codigo, String nombre, double n1, double n2, double n3) {
        double promedio() { return (n1 + n2 + n3) / 3.0; }
    }

    public static void main(String[] args) throws IOException {
        crearCSVDeEjemplo("notas.csv");
        List<Nota> notas = leerCSV("notas.csv");
        escribirResultados(notas, "resultados.txt");
    }

    static void crearCSVDeEjemplo(String archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            pw.println("codigo,nombre,nota1,nota2,nota3");      // cabecera
            pw.println("2021001,Ana Torres,15,17,14");
            pw.println("2021002,Luis Ramírez,9,10,8");
            pw.println("2021003,María Núñez,18,19,20");
            pw.println("2021004,Pedro Ríos,doce,14,15");       // error a propósito: "doce" no es número
            pw.println("2021005,Rosa Vela,10,12");             // error a propósito: falta una nota
            pw.println("");                                    // línea vacía
            pw.println("2021006,Jorge Pinedo,16,15,17");
        }
        System.out.println("Creado " + archivo);
    }

    static List<Nota> leerCSV(String archivo) throws IOException {
        List<Nota> notas = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String cabecera = r.readLine();                  // la primera línea no son datos
            System.out.println("Cabecera: " + cabecera);

            String linea;
            int numLinea = 1;
            while ((linea = r.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()) continue;               // saltar líneas vacías

                String[] campos = linea.split(",");
                try {
                    if (campos.length != 5)
                        throw new IllegalArgumentException("se esperaban 5 campos y hay " + campos.length);
                    notas.add(new Nota(campos[0].trim(), campos[1].trim(),
                            Double.parseDouble(campos[2].trim()),
                            Double.parseDouble(campos[3].trim()),
                            Double.parseDouble(campos[4].trim())));
                } catch (NumberFormatException e) {
                    System.out.println("  Línea " + numLinea + " ignorada: número inválido -> " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("  Línea " + numLinea + " ignorada: " + e.getMessage());
                }
            }
        }
        System.out.println("Registros válidos: " + notas.size());
        return notas;
    }

    static void escribirResultados(List<Nota> notas, String archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            pw.printf("%-8s %-15s %8s %s%n", "CÓDIGO", "NOMBRE", "PROMEDIO", "ESTADO");
            for (Nota n : notas) {
                pw.printf("%-8s %-15s %8.2f %s%n", n.codigo(), n.nombre(), n.promedio(),
                        n.promedio() >= 10.5 ? "APROBADO" : "DESAPROBADO");
            }
        }
        System.out.println("Resultados escritos en " + archivo + ":");
        // Leemos el archivo recién creado para mostrarlo en consola
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            r.lines().forEach(l -> System.out.println("  " + l));
        }
    }
}
