/*
 CASO 10 - Registro de notas: escribir, leer, procesar y generar un reporte

 Flujo completo con lo visto en clase:
   1) FileWriter (modo agregar)            -> registra "Nombre: nota" en notas.txt
   2) FileInputStream + ISR + BufferedReader -> lee línea por línea en UTF-8
   3) split(":")                            -> separa nombre y nota
   4) FileWriter                            -> escribe reporte_notas.txt con los resultados
 */
package Nivel2_Intermedio;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class Caso10_RegistroNotas {

    // Listas paralelas: en la misma posición están el nombre y su nota.
    static ArrayList<String> nombres = new ArrayList<>();
    static ArrayList<Integer> notas = new ArrayList<>();

    // Agrega un alumno al final del archivo.
    public static void registrar(String ruta, String nombre, int nota) throws IOException {
        FileWriter fw = new FileWriter(ruta, true);
        fw.write(nombre + ": " + nota + "\n");
        fw.close();
    }

    // Lee el archivo y llena las listas; ignora líneas vacías o mal escritas.
    public static void cargar(String ruta) throws IOException {
        nombres.clear();
        notas.clear();
        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), "utf-8"));
        String linea;
        while ((linea = in.readLine()) != null) {
            String[] partes = linea.split(":");   // "Begoña: 20" -> ["Begoña", " 20"]
            if (partes.length == 2) {
                try {
                    notas.add(Integer.parseInt(partes[1].trim()));   // trim quita los espacios
                    nombres.add(partes[0].trim());
                } catch (NumberFormatException ex) {
                    System.out.println("Línea ignorada (nota inválida): " + linea);
                }
            }
        }
        in.close();
    }

    // Calcula promedio, mayor, menor y aprobados, y lo guarda en un reporte.
    public static void generarReporte(String ruta) throws IOException {
        if (notas.isEmpty()) {
            System.out.println("No hay notas para el reporte.");
            return;
        }
        int suma = 0, mayor = 0, menor = 0, aprobados = 0;
        for (int i = 0; i < notas.size(); i++) {
            int n = notas.get(i);
            suma += n;
            if (n > notas.get(mayor)) mayor = i;   // se guarda la POSICIÓN del mayor
            if (n < notas.get(menor)) menor = i;
            if (n >= 11) aprobados++;              // sistema vigesimal: se aprueba con 11
        }
        double promedio = (double) suma / notas.size();

        FileWriter fw = new FileWriter(ruta);
        fw.write("===== REPORTE DE NOTAS =====\n");
        for (int i = 0; i < nombres.size(); i++) {
            fw.write(String.format("%-10s %2d  %s%n", nombres.get(i), notas.get(i),
                    notas.get(i) >= 11 ? "Aprobado" : "Desaprobado"));
        }
        fw.write("----------------------------\n");
        fw.write(String.format("Promedio: %.2f%n", promedio));
        fw.write("Mayor:    " + nombres.get(mayor) + " (" + notas.get(mayor) + ")\n");
        fw.write("Menor:    " + nombres.get(menor) + " (" + notas.get(menor) + ")\n");
        fw.write("Aprobados: " + aprobados + " de " + notas.size() + "\n");
        fw.close();
    }

    // Muestra un archivo de texto en consola.
    public static void mostrar(String ruta) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), "utf-8"));
        String linea;
        while ((linea = in.readLine()) != null) {
            System.out.println(linea);
        }
        in.close();
    }

    // Registra alumnos de ejemplo, procesa el archivo y muestra el reporte.
    public static void main(String[] args) throws IOException {
        new FileWriter("notas.txt").close();   // truco: abrir sin true y cerrar = vaciar el archivo

        registrar("notas.txt", "Ana", 18);
        registrar("notas.txt", "Luis", 9);
        registrar("notas.txt", "Begoña", 20);
        registrar("notas.txt", "José", 10);
        registrar("notas.txt", "Martín", 14);
        registrar("notas.txt", "Iñaki", 7);

        cargar("notas.txt");
        generarReporte("reporte_notas.txt");
        mostrar("reporte_notas.txt");
    }
}
