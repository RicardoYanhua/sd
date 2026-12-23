import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;

/**
 * CASO 1 · Copiar un archivo con FileInputStream + FileOutputStream.
 *
 * Compara dos formas de copiar:
 *   a) byte a byte  -> una llamada al sistema operativo POR CADA byte (muy lento)
 *   b) por bloques  -> una llamada cada 8 KB (cientos de veces más rápido)
 *
 * Como copia bytes "crudos", funciona con cualquier tipo de archivo (imagen, PDF, etc.).
 *
 * Uso: java -cp bin CopiarArchivo                    (genera un archivo de prueba de 1 MB)
 *      java -cp bin CopiarArchivo origen.pdf copia.pdf
 */
public class CopiarArchivo {

    public static void main(String[] args) throws IOException {
        String origen  = args.length > 0 ? args[0] : "prueba_1MB.bin";
        String destino = args.length > 1 ? args[1] : "copia.bin";

        if (args.length == 0) generarArchivoPrueba(origen, 1024 * 1024);

        long t0 = System.nanoTime();
        long n1 = copiarByteAByte(origen, "copia_lenta.bin");
        long t1 = System.nanoTime();
        long n2 = copiarPorBloques(origen, destino);
        long t2 = System.nanoTime();

        System.out.printf("Byte a byte : %,d bytes en %,d ms%n", n1, (t1 - t0) / 1_000_000);
        System.out.printf("Por bloques : %,d bytes en %,d ms%n", n2, (t2 - t1) / 1_000_000);
        System.out.println("¿La copia es idéntica al original? " + sonIguales(origen, destino));
    }

    /** Crea un archivo con bytes aleatorios para tener algo que copiar. */
    static void generarArchivoPrueba(String nombre, int tamano) throws IOException {
        byte[] datos = new byte[tamano];
        new Random(42).nextBytes(datos);          // semilla fija: siempre el mismo contenido
        try (FileOutputStream out = new FileOutputStream(nombre)) {
            out.write(datos);
        }
        System.out.printf("Archivo de prueba creado: %s (%,d bytes)%n", nombre, tamano);
    }

    /** a) Lee un byte y lo escribe, repetido millones de veces. Lento a propósito. */
    static long copiarByteAByte(String origen, String destino) throws IOException {
        long total = 0;
        // Se pueden abrir varios recursos en el mismo try; se cierran en orden inverso.
        try (FileInputStream in = new FileInputStream(origen);
             FileOutputStream out = new FileOutputStream(destino)) {
            int b;
            while ((b = in.read()) != -1) {
                out.write(b);
                total++;
            }
        }
        return total;
    }

    /** b) Usa un arreglo de 8 KB como "balde": lo llena, lo vacía en el destino, y repite. */
    static long copiarPorBloques(String origen, String destino) throws IOException {
        long total = 0;
        try (FileInputStream in = new FileInputStream(origen);
             FileOutputStream out = new FileOutputStream(destino)) {
            byte[] buffer = new byte[8192];
            int leidos;
            while ((leidos = in.read(buffer)) != -1) {
                out.write(buffer, 0, leidos);     // escribe SOLO lo que se leyó en esta vuelta
                total += leidos;
            }
            // Desde Java 9 todo lo anterior se puede reemplazar por: in.transferTo(out);
        }
        return total;
    }

    /** Compara dos archivos byte por byte. */
    static boolean sonIguales(String a, String b) throws IOException {
        try (FileInputStream inA = new FileInputStream(a);
             FileInputStream inB = new FileInputStream(b)) {
            byte[] bufA = new byte[8192], bufB = new byte[8192];
            while (true) {
                int nA = inA.readNBytes(bufA, 0, bufA.length);   // readNBytes llena el buffer completo si puede
                int nB = inB.readNBytes(bufB, 0, bufB.length);
                if (nA != nB) return false;
                if (nA == 0) return true;                          // ambos terminaron
                if (!java.util.Arrays.equals(bufA, 0, nA, bufB, 0, nB)) return false;
            }
        }
    }
}
