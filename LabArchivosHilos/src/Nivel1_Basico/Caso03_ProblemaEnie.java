/*
 CASO 03 - El problema de la ñ  (diapositiva 5)

 En UTF-8 la ñ y las vocales con tilde ocupan DOS bytes.
   - Leyendo byte por byte y haciendo (char) a cada byte -> "AÃ±o"  (la ñ se rompe)
   - Leyendo como caracteres con InputStreamReader UTF-8 -> "Año"   (los 2 bytes se juntan)
 */
package Nivel1_Basico;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class Caso03_ProblemaEnie {

    // Guarda el texto en UTF-8 usando bytes.
    public static void guardar(String ruta, String texto) throws IOException {
        FileOutputStream fos = new FileOutputStream(ruta);
        fos.write(texto.getBytes("utf-8"));
        fos.close();
    }

    // FORMA INCORRECTA para texto: cada byte se convierte en una letra.
    public static String leerByteAByte(String ruta) throws IOException {
        FileInputStream fis = new FileInputStream(ruta);
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = fis.read()) != -1) {
            sb.append((char) b);   // 195 -> 'Ã' y 177 -> '±' : la ñ sale partida en dos
        }
        fis.close();
        return sb.toString();
    }

    // FORMA CORRECTA: InputStreamReader junta los bytes de cada letra según UTF-8.
    public static String leerComoCaracteres(String ruta) throws IOException {
        InputStreamReader isr = new InputStreamReader(new FileInputStream(ruta), "utf-8");
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = isr.read()) != -1) {   // aquí read() devuelve una LETRA, no un byte
            sb.append((char) c);
        }
        isr.close();
        return sb.toString();
    }

    // Compara las dos lecturas con varias palabras con ñ y tildes.
    public static void main(String[] args) throws IOException {
        String texto = "Año, canción, pingüino, ÑANDÚ";
        guardar("enie.txt", texto);

        System.out.println("Texto original:      " + texto);
        System.out.println("Letras del texto:    " + texto.length());
        System.out.println("Bytes en el archivo: " + texto.getBytes("utf-8").length);
        System.out.println();
        System.out.println("Byte por byte:   " + leerByteAByte("enie.txt"));
        System.out.println("Como caracteres: " + leerComoCaracteres("enie.txt"));
    }
}
