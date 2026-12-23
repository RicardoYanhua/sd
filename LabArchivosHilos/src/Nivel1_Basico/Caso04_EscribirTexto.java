/*
 CASO 04 - FileWriter: escribir TEXTO directamente  (diapositiva 10)

 write() recibe un String, no hace falta getBytes.
   new FileWriter("notas.txt")        -> REEMPLAZA lo que había
   new FileWriter("notas.txt", true)  -> AGREGA al final
 */
package Nivel1_Basico;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Caso04_EscribirTexto {

    // Escribe las notas iniciales borrando el contenido anterior.
    public static void escribirNotas(String ruta) throws IOException {
        FileWriter fw = new FileWriter(ruta);   // modo reemplazar
        fw.write("Ana: 18\n");
        fw.write("Luis: 15\n");
        fw.close();
    }

    // Agrega una nota al final sin borrar las anteriores.
    public static void agregarNota(String ruta, String nombre, int nota) throws IOException {
        FileWriter fw = new FileWriter(ruta, true);   // true = modo agregar
        fw.write(nombre + ": " + nota + "\n");
        fw.close();
    }

    // Muestra el contenido del archivo (lectura sencilla con FileReader).
    public static void mostrar(String titulo, String ruta) throws IOException {
        System.out.println("---- " + titulo + " ----");
        FileReader fr = new FileReader(ruta);
        int c;
        while ((c = fr.read()) != -1) {
            System.out.print((char) c);
        }
        fr.close();
    }

    // Prueba la diferencia entre reemplazar y agregar.
    public static void main(String[] args) throws IOException {
        escribirNotas("notas.txt");
        mostrar("Después de escribir", "notas.txt");

        agregarNota("notas.txt", "Sofía", 17);
        agregarNota("notas.txt", "Ñique", 12);
        mostrar("Después de agregar 2", "notas.txt");

        escribirNotas("notas.txt");   // se vuelve a usar el modo reemplazar
        mostrar("Después de reemplazar otra vez", "notas.txt");
    }
}
