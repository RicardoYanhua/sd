/*
 CASO 01 - FileOutputStream: escribir BYTES en un archivo  (diapositiva 3)

 Un archivo siempre guarda bytes. Para escribir texto con FileOutputStream
 primero hay que convertirlo en bytes con getBytes("utf-8").
 */
package Nivel1_Basico;

import java.io.FileOutputStream;
import java.io.IOException;

public class Caso01_EscribirBytes {

    // Convierte el texto en bytes y los escribe en el archivo (reemplaza el contenido).
    public static void escribirBytes(String ruta, String texto) throws IOException {
        FileOutputStream fos = new FileOutputStream(ruta);   // crea el archivo si no existe

        byte[] bytes = texto.getBytes("utf-8");   // texto -> bytes (la ñ ocupa 2 bytes)
        fos.write(bytes);                         // guarda todos los bytes de una vez

        fos.close();
    }

    // Agrega texto al FINAL del archivo: el "true" activa el modo agregar (append).
    public static void agregarBytes(String ruta, String texto) throws IOException {
        FileOutputStream fos = new FileOutputStream(ruta, true);
        fos.write(texto.getBytes("utf-8"));
        fos.close();
    }

    // Muestra en consola cada letra con los bytes que ocupa en UTF-8.
    public static void mostrarBytes(String texto) throws IOException {
        System.out.println("Texto: \"" + texto + "\"");
        for (int i = 0; i < texto.length(); i++) {
            String letra = String.valueOf(texto.charAt(i));
            byte[] b = letra.getBytes("utf-8");

            System.out.print("  " + letra + " -> ");
            for (byte x : b) {
                // byte en Java va de -128 a 127; "& 0xFF" lo pasa al rango 0..255
                System.out.print((x & 0xFF) + " ");
            }
            System.out.println("(" + b.length + " byte" + (b.length > 1 ? "s" : "") + ")");
        }
    }

    // Escribe "Hola", luego agrega una línea con ñ, y muestra los bytes de cada texto.
    public static void main(String[] args) throws IOException {
        escribirBytes("datos.txt", "Hola");
        agregarBytes("datos.txt", "\nAño");
        System.out.println("Archivo datos.txt creado.\n");

        mostrarBytes("Hola");
        mostrarBytes("Año");
    }
}
