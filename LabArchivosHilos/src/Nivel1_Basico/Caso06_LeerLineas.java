/*
 CASO 06 - Leer texto línea por línea  (diapositivas 7, 8 y 9)

 FileInputStream + InputStreamReader + BufferedReader
   - Muestra bien tildes y ñ porque NOSOTROS elegimos la codificación (UTF-8)
   - readLine() entrega líneas completas
   - Es rápida porque lee por bloques (buffer)
 */
package Nivel1_Basico;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public class Caso06_LeerLineas {

    // Lee el archivo y muestra cada línea con su número.
    public static void leerLineas(String ruta) throws IOException {
        File file = new File(ruta);
        FileInputStream fis = new FileInputStream(file);                            // 1) bytes
        BufferedReader in = new BufferedReader(new InputStreamReader(fis, "utf-8")); // 2) letras 3) líneas

        String linea;
        int n = 1;
        while ((linea = in.readLine()) != null) {   // null = ya no quedan líneas
            System.out.println(n + " | " + linea);
            n++;
        }
        in.close();   // cierra también el InputStreamReader y el FileInputStream
    }

    // Busca las líneas que contienen una palabra (sin importar mayúsculas).
    public static void buscar(String ruta, String palabra) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), "utf-8"));
        String linea;
        int n = 1;
        boolean encontrada = false;
        while ((linea = in.readLine()) != null) {
            if (linea.toLowerCase().contains(palabra.toLowerCase())) {
                System.out.println("  Línea " + n + ": " + linea);
                encontrada = true;
            }
            n++;
        }
        in.close();
        if (!encontrada) {
            System.out.println("  No se encontró \"" + palabra + "\"");
        }
    }

    // Crea notas.txt con tildes y ñ, lo lee y hace dos búsquedas.
    public static void main(String[] args) throws IOException {
        FileWriter fw = new FileWriter("notas.txt");
        fw.write("Ana: 18\nLuis: 15\nBegoña: 20\nJosé: 9\nMartín: 13\n");
        fw.close();

        leerLineas("notas.txt");

        System.out.println("\nBuscar \"ñ\":");
        buscar("notas.txt", "ñ");
        System.out.println("Buscar \"pedro\":");
        buscar("notas.txt", "pedro");
    }
}
