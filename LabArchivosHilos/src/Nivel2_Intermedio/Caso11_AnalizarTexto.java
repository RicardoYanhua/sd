/*
 CASO 11 - Analizar un archivo de texto

 Se lee con BufferedReader + UTF-8 (para contar bien las tildes y la ñ) y se calcula:
 líneas, palabras, letras, vocales, letras con tilde/ñ y la palabra más repetida.
 También se compara: letras (caracteres) vs bytes del archivo.
 */
package Nivel2_Intermedio;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class Caso11_AnalizarTexto {

    // Recorre el archivo una sola vez y muestra todas las estadísticas.
    public static void analizar(String ruta) throws IOException {
        int lineas = 0, palabras = 0, caracteres = 0, vocales = 0, especiales = 0;
        HashMap<String, Integer> frecuencia = new HashMap<>();   // palabra -> veces que aparece

        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), "utf-8"));
        String linea;
        while ((linea = in.readLine()) != null) {
            lineas++;
            caracteres += linea.length();

            // Se cuentan letra por letra las vocales y las letras especiales del español.
            for (char c : linea.toLowerCase().toCharArray()) {
                if ("aeiouáéíóúü".indexOf(c) >= 0) vocales++;
                if ("áéíóúüñ".indexOf(c) >= 0) especiales++;
            }

            // Se separan las palabras: todo lo que NO sea letra o número es separador.
            for (String p : linea.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
                if (!p.isEmpty()) {
                    palabras++;
                    Integer veces = frecuencia.get(p);
                    frecuencia.put(p, veces == null ? 1 : veces + 1);
                }
            }
        }
        in.close();

        // Busca la palabra con más apariciones.
        String masRepetida = "-";
        int max = 0;
        for (Map.Entry<String, Integer> e : frecuencia.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                masRepetida = e.getKey();
            }
        }

        System.out.println("Archivo:            " + ruta);
        System.out.println("Líneas:             " + lineas);
        System.out.println("Palabras:           " + palabras);
        System.out.println("Caracteres:         " + caracteres + "  (sin contar saltos de línea)");
        System.out.println("Bytes del archivo:  " + new File(ruta).length()
                + "  (son más porque ñ y tildes ocupan 2 bytes y cada \\n ocupa 1)");
        System.out.println("Vocales:            " + vocales);
        System.out.println("Con tilde o ñ:      " + especiales);
        System.out.println("Palabras distintas: " + frecuencia.size());
        System.out.println("Más repetida:       \"" + masRepetida + "\" (" + max + " veces)");
    }

    // Crea un texto de ejemplo y lo analiza.
    public static void main(String[] args) throws IOException {
        FileWriter fw = new FileWriter("texto.txt");
        fw.write("Un sistema distribuido es un conjunto de computadoras\n");
        fw.write("que se comunican por la red y trabajan como un solo sistema.\n");
        fw.write("Cada nodo ejecuta sus tareas en hilos, al mismo tiempo.\n");
        fw.write("El año pasado, la compañía migró su sistema a la nube.\n");
        fw.close();

        analizar("texto.txt");
    }
}
