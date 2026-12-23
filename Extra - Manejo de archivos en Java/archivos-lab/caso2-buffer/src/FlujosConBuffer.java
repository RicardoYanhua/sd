import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * CASO 2 · Flujos con BUFFER: BufferedInputStream y BufferedOutputStream.
 *
 * Patrón DECORADOR: un flujo "envuelve" a otro para añadirle una capacidad.
 *
 *     new BufferedInputStream( new FileInputStream("a.bin") )
 *         ^ añade un buffer         ^ sabe leer del disco
 *
 * El buffer interno (8 KB por defecto) hace que, aunque el programa llame a read()
 * byte a byte, el disco se lea de 8 KB en 8 KB. Así el código simple también es rápido.
 *
 * Uso: java -cp bin FlujosConBuffer
 */
public class FlujosConBuffer {

    static final String ARCHIVO = "datos_2MB.bin";
    static final int TAMANO = 2 * 1024 * 1024;

    public static void main(String[] args) throws IOException {
        escribirConBuffer();

        long t0 = System.nanoTime();
        long sumaSin = leerSinBuffer();
        long t1 = System.nanoTime();
        long sumaCon = leerConBuffer();
        long t2 = System.nanoTime();

        // Las dos lecturas recorren el archivo byte a byte con read(); solo cambia el buffer.
        System.out.printf("Sin buffer : suma=%d  %,d ms%n", sumaSin, (t1 - t0) / 1_000_000);
        System.out.printf("Con buffer : suma=%d  %,d ms%n", sumaCon, (t2 - t1) / 1_000_000);

        demostrarFlush();
    }

    /** Escribe 2 MB byte a byte, pero gracias al buffer solo se va al disco cada 8 KB. */
    static void escribirConBuffer() throws IOException {
        try (BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(ARCHIVO))) {
            for (int i = 0; i < TAMANO; i++) {
                out.write(i % 256);
            }
        } // close() hace flush() del buffer y cierra también el FileOutputStream interno
        System.out.printf("Escrito %s (%,d bytes)%n", ARCHIVO, TAMANO);
    }

    /** read() directo sobre FileInputStream: una llamada al sistema operativo por byte. */
    static long leerSinBuffer() throws IOException {
        long suma = 0;
        try (FileInputStream in = new FileInputStream(ARCHIVO)) {
            int b;
            while ((b = in.read()) != -1) suma += b;
        }
        return suma;
    }

    /** read() sobre BufferedInputStream: la mayoría de llamadas se resuelven en memoria. */
    static long leerConBuffer() throws IOException {
        long suma = 0;
        // Se puede indicar el tamaño del buffer en el segundo parámetro (aquí 64 KB).
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(ARCHIVO), 64 * 1024)) {
            int b;
            while ((b = in.read()) != -1) suma += b;
        }
        return suma;
    }

    /**
     * flush(): obliga a mandar al disco lo que está en el buffer SIN cerrar el flujo.
     * Si un programa termina sin close() ni flush(), lo que quedó en el buffer SE PIERDE.
     */
    static void demostrarFlush() throws IOException {
        String nombre = "flush.txt";
        BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(nombre));
        out.write("Hola".getBytes());
        System.out.println("\nAntes de flush(), tamaño en disco: " + new java.io.File(nombre).length() + " bytes");
        out.flush();
        System.out.println("Después de flush(), tamaño en disco: " + new java.io.File(nombre).length() + " bytes");
        out.close();
    }
}
