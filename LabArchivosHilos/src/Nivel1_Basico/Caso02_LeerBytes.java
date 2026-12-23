/*
 CASO 02 - FileInputStream: leer los BYTES de un archivo, uno por uno  (diapositiva 4)

 read() devuelve un byte como número (0..255) y -1 cuando el archivo termina.
 El archivo debe existir; si no, lanza FileNotFoundException.
 */
package Nivel1_Basico;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

public class Caso02_LeerBytes {

    // Lee el archivo byte por byte, muestra cada número y devuelve cuántos leyó.
    public static int leerBytes(String ruta) throws IOException {
        FileInputStream fis = new FileInputStream(ruta);

        int b;
        int cantidad = 0;
        // Patrón clásico: leer, guardar en b y comparar con -1 en la misma línea.
        while ((b = fis.read()) != -1) {
            System.out.print(b + " ");
            cantidad++;
        }
        System.out.println();

        fis.close();
        return cantidad;
    }

    // Lee el archivo y compara los bytes contados con el tamaño que informa File.
    public static void main(String[] args) throws IOException {
        // Se prepara el archivo con el Caso 01 para que este caso funcione solo.
        Caso01_EscribirBytes.escribirBytes("datos.txt", "Hola");

        int leidos = leerBytes("datos.txt");
        System.out.println("Bytes leídos: " + leidos);
        System.out.println("Tamaño según File.length(): " + new File("datos.txt").length());

        // Qué pasa si el archivo no existe: se captura la excepción.
        try {
            leerBytes("no_existe.txt");
        } catch (FileNotFoundException ex) {
            System.out.println("\nError esperado: " + ex.getMessage());
        }
    }
}
