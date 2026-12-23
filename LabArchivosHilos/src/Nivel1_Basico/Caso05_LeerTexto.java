/*
 CASO 05 - FileReader: leer los CARACTERES de un archivo de texto  (diapositiva 11)

 read() devuelve un carácter como número; (char) lo convierte en letra; -1 al terminar.
 Diferencia con el Caso 02: aquí la ñ es UN solo número (241), no dos bytes (195 177).
 */
package Nivel1_Basico;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Caso05_LeerTexto {

    // Lee carácter por carácter y lo muestra tal cual.
    public static void leerTexto(String ruta) throws IOException {
        FileReader fr = new FileReader(ruta);
        int c;
        while ((c = fr.read()) != -1) {
            System.out.print((char) c);   // (char) convierte el número en letra
        }
        fr.close();
    }

    // Muestra cada carácter junto con su código, para compararlo con los bytes.
    public static void mostrarCodigos(String ruta) throws IOException {
        FileReader fr = new FileReader(ruta);
        int c;
        while ((c = fr.read()) != -1) {
            if (c == '\n') {
                System.out.println("  [\\n] -> " + c);
            } else {
                System.out.println("  " + (char) c + " -> " + c);
            }
        }
        fr.close();
    }

    // FileReader no tiene readLine: para contar líneas contamos los '\n'.
    public static int contarLineas(String ruta) throws IOException {
        FileReader fr = new FileReader(ruta);
        int c, lineas = 0;
        while ((c = fr.read()) != -1) {
            if (c == '\n') {
                lineas++;
            }
        }
        fr.close();
        return lineas;
    }

    // Crea un archivo de prueba y lo lee de tres maneras.
    public static void main(String[] args) throws IOException {
        FileWriter fw = new FileWriter("notas.txt");
        fw.write("Ana: 18\nLuis: 15\n");
        fw.close();

        leerTexto("notas.txt");
        System.out.println("Líneas: " + contarLineas("notas.txt"));

        FileWriter fw2 = new FileWriter("palabra.txt");
        fw2.write("Año\n");
        fw2.close();
        System.out.println("\nCódigos de cada carácter de palabra.txt:");
        mostrarCodigos("palabra.txt");
    }
}
