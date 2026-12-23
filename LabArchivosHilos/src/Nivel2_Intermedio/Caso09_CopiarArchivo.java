/*
 CASO 09 - Copiar cualquier archivo con bytes (imagen, audio, PDF)  (diapositivas 6 y 13)

 FileInputStream/FileOutputStream sirven para CUALQUIER archivo y lo copian sin dañarlo.
 Desventaja: leer de uno en uno es lento en archivos grandes.
 Aquí se compara:
   A) byte por byte        -> read()  /  write(int)
   B) por bloques de bytes -> read(byte[]) / write(byte[], 0, n)  (la idea del "buffer")
 */
package Nivel2_Intermedio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;
import javax.swing.JFileChooser;

public class Caso09_CopiarArchivo {

    // A) Copia leyendo y escribiendo un byte a la vez.
    public static void copiarByteAByte(File origen, File destino) throws IOException {
        FileInputStream fis = new FileInputStream(origen);
        FileOutputStream fos = new FileOutputStream(destino);
        int b;
        while ((b = fis.read()) != -1) {
            fos.write(b);   // se escribe el mismo número que se leyó: el archivo no se daña
        }
        fis.close();
        fos.close();
    }

    // B) Copia por bloques de 4096 bytes: muchas menos llamadas, mucho más rápido.
    public static void copiarPorBloques(File origen, File destino) throws IOException {
        FileInputStream fis = new FileInputStream(origen);
        FileOutputStream fos = new FileOutputStream(destino);
        byte[] bloque = new byte[4096];
        int n;
        // read(bloque) llena el arreglo y devuelve CUÁNTOS bytes leyó (o -1 al final).
        while ((n = fis.read(bloque)) != -1) {
            fos.write(bloque, 0, n);   // escribe solo los n bytes válidos
        }
        fis.close();
        fos.close();
    }

    // Compara dos archivos byte por byte para comprobar que la copia es idéntica.
    public static boolean sonIguales(File a, File b) throws IOException {
        if (a.length() != b.length()) {
            return false;
        }
        FileInputStream f1 = new FileInputStream(a);
        FileInputStream f2 = new FileInputStream(b);
        byte[] b1 = new byte[4096], b2 = new byte[4096];
        int n1;
        boolean iguales = true;
        while (iguales && (n1 = f1.read(b1)) != -1) {
            f2.read(b2, 0, n1);
            for (int i = 0; i < n1; i++) {
                if (b1[i] != b2[i]) {
                    iguales = false;
                    break;
                }
            }
        }
        f1.close();
        f2.close();
        return iguales;
    }

    // Si no se elige un archivo, crea uno de prueba con bytes al azar (como si fuera una imagen).
    public static File crearArchivoPrueba(int kilobytes) throws IOException {
        File f = new File("prueba.bin");
        byte[] datos = new byte[kilobytes * 1024];
        new Random().nextBytes(datos);
        FileOutputStream fos = new FileOutputStream(f);
        fos.write(datos);
        fos.close();
        return f.getAbsoluteFile();   // ruta completa, así getParent() no es null
    }

    // Elige un archivo, lo copia de las dos formas y mide cuánto tarda cada una.
    public static void main(String[] args) throws IOException {
        File origen;
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elige una imagen, PDF o audio (Cancelar = archivo de prueba)");
        if (!java.awt.GraphicsEnvironment.isHeadless()
                && selector.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            origen = selector.getSelectedFile();
        } else {
            origen = crearArchivoPrueba(500);   // 500 KB
        }

        File copiaA = new File(origen.getParent(), "copiaA_" + origen.getName());
        File copiaB = new File(origen.getParent(), "copiaB_" + origen.getName());
        System.out.println("Origen: " + origen.getAbsolutePath() + " (" + origen.length() + " bytes)");

        long t0 = System.currentTimeMillis();
        copiarByteAByte(origen, copiaA);
        long t1 = System.currentTimeMillis();
        copiarPorBloques(origen, copiaB);
        long t2 = System.currentTimeMillis();

        System.out.println("A) Byte por byte: " + (t1 - t0) + " ms  -> idéntica: " + sonIguales(origen, copiaA));
        System.out.println("B) Por bloques:   " + (t2 - t1) + " ms  -> idéntica: " + sonIguales(origen, copiaB));
        System.out.println("Copias en: " + copiaA.getParent());
    }
}
