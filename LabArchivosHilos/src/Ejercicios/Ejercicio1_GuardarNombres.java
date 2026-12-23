/*
 EJERCICIO 1 - Guardar nombres
 Escribe cinco nombres en alumnos.txt con FileWriter, uno por línea.

 Se incluyen nombres con ñ y tilde para usarlos luego en el Ejercicio 2.
 Nota: desde Java 18, FileWriter usa UTF-8 por defecto. Además, este proyecto
 se ejecuta con -Dfile.encoding=UTF-8 (ver Propiedades > Run), así las tildes
 se guardan bien aunque se use una versión anterior de Java.
 */
package Ejercicios;

import java.io.FileWriter;
import java.io.IOException;

public class Ejercicio1_GuardarNombres {

    // Guarda cada nombre del arreglo en una línea distinta del archivo.
    public static void guardarNombres(String[] nombres, String ruta) throws IOException {
        // FileWriter crea el archivo si no existe y REEMPLAZA lo que tenía.
        FileWriter fw = new FileWriter(ruta);

        for (String nombre : nombres) {
            fw.write(nombre + "\n");   // \n hace el salto de línea: un nombre por línea
        }

        fw.close();                    // sin close() el texto puede no llegar al archivo
    }

    // Prepara los cinco nombres y los guarda en alumnos.txt.
    public static void main(String[] args) throws IOException {
        String[] nombres = {"Ana", "Luis", "Begoña", "José", "Martín"};

        guardarNombres(nombres, "alumnos.txt");

        System.out.println("Se guardaron " + nombres.length + " nombres en alumnos.txt");
        System.out.println("Ahora ejecuta Ejercicio2_LeerNombres para leerlos.");
    }
}
