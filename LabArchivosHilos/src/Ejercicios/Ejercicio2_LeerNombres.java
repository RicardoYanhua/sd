/*
 EJERCICIO 2 - Leer nombres
 Lee alumnos.txt con BufferedReader y UTF-8. Incluye un nombre con ñ o tilde.

 Cadena de clases (diapositiva 8):
   FileInputStream   -> abre el archivo y lee los BYTES
   InputStreamReader -> convierte los bytes en LETRAS usando UTF-8
   BufferedReader    -> junta las letras y entrega la LÍNEA completa
 */
package Ejercicios;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class Ejercicio2_LeerNombres {

    // Lee el archivo línea por línea y muestra cada nombre numerado.
    public static void leerNombres(String ruta) throws IOException {
        File file = new File(ruta);

        // Las tres clases trabajando juntas: bytes -> letras (UTF-8) -> líneas.
        FileInputStream fis = new FileInputStream(file);
        BufferedReader in = new BufferedReader(new InputStreamReader(fis, "utf-8"));

        String linea;
        int numero = 1;
        // readLine() devuelve la línea completa, y null cuando ya no quedan más.
        while ((linea = in.readLine()) != null) {
            System.out.println(numero + ". " + linea);
            numero++;
        }

        in.close();   // al cerrar "in" también se cierra "fis"
        System.out.println("Total de nombres leídos: " + (numero - 1));
    }

    // Verifica que exista alumnos.txt; si no existe, lo crea con el Ejercicio 1.
    public static void main(String[] args) throws IOException {
        if (!new File("alumnos.txt").exists()) {
            System.out.println("alumnos.txt no existe, se crea con el Ejercicio 1...");
            Ejercicio1_GuardarNombres.main(args);
            System.out.println();
        }
        leerNombres("alumnos.txt");
    }
}
