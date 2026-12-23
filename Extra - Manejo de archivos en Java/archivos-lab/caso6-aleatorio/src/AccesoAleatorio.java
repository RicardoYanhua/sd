import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * CASO 6 · Acceso ALEATORIO (directo) con RandomAccessFile.
 *
 * Los flujos (FileInputStream, etc.) son SECUENCIALES: para llegar al registro 1000
 * hay que leer los 999 anteriores. RandomAccessFile tiene un "puntero" que se puede
 * mover a cualquier posición con seek(), y permite LEER y ESCRIBIR en el mismo archivo.
 *
 * Truco: si todos los registros miden lo mismo, la posición del registro i es
 *        i * TAMANO_REGISTRO  -> se llega a él directamente, como en un arreglo.
 *
 * Registro de tamaño fijo (52 bytes):
 *   código  int         4 bytes
 *   nombre  20 chars   40 bytes (cada char ocupa 2 bytes; se rellena con espacios)
 *   nota    double      8 bytes
 *
 * Uso: java -cp bin AccesoAleatorio
 */
public class AccesoAleatorio {

    static final int LARGO_NOMBRE = 20;
    static final int TAMANO_REGISTRO = 4 + LARGO_NOMBRE * 2 + 8;   // 52

    public static void main(String[] args) throws IOException {
        String archivo = "registros.dat";

        // Modos: "r" = solo lectura, "rw" = lectura y escritura (crea el archivo si no existe)
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            raf.setLength(0);   // vaciar el archivo por si existía de una ejecución anterior

            escribirRegistro(raf, 0, 100, "Ana Torres", 15.0);
            escribirRegistro(raf, 1, 101, "Luis Ramírez", 11.0);
            escribirRegistro(raf, 2, 102, "María Núñez", 19.0);
            escribirRegistro(raf, 3, 103, "Pedro Ríos", 9.5);
            escribirRegistro(raf, 4, 104, "Un nombre demasiado largo para el campo", 14.0);

            System.out.println("Archivo: " + raf.length() + " bytes = "
                    + (raf.length() / TAMANO_REGISTRO) + " registros de " + TAMANO_REGISTRO + " bytes");
            listar(raf);

            // Ir DIRECTAMENTE al registro 3 sin leer los anteriores
            System.out.println("\nLectura directa del registro 3:");
            leerRegistro(raf, 3);

            // Modificar SOLO la nota del registro 1 (en el sitio, sin reescribir el archivo)
            long posNota = 1L * TAMANO_REGISTRO + 4 + LARGO_NOMBRE * 2;
            raf.seek(posNota);
            raf.writeDouble(13.5);
            System.out.println("\nNota del registro 1 cambiada a 13.5 escribiendo en el byte " + posNota);

            // Agregar un registro al final: seek(length())
            int nuevo = (int) (raf.length() / TAMANO_REGISTRO);
            escribirRegistro(raf, nuevo, 105, "Rosa Vela", 16.0);
            System.out.println("Agregado el registro " + nuevo + " al final");

            listar(raf);
        }
    }

    static void escribirRegistro(RandomAccessFile raf, int indice, int codigo, String nombre, double nota)
            throws IOException {
        raf.seek((long) indice * TAMANO_REGISTRO);   // mover el puntero al inicio del registro
        raf.writeInt(codigo);
        raf.writeChars(ajustar(nombre));                 // siempre exactamente 20 caracteres
        raf.writeDouble(nota);
    }

    static void leerRegistro(RandomAccessFile raf, int indice) throws IOException {
        raf.seek((long) indice * TAMANO_REGISTRO);
        int codigo = raf.readInt();
        StringBuilder nombre = new StringBuilder();
        for (int i = 0; i < LARGO_NOMBRE; i++) nombre.append(raf.readChar());
        double nota = raf.readDouble();
        System.out.printf("  [%d] pos=%3d  código=%d  nombre=%-20s  nota=%5.2f%n",
                indice, (long) indice * TAMANO_REGISTRO, codigo, nombre.toString().trim(), nota);
    }

    static void listar(RandomAccessFile raf) throws IOException {
        System.out.println("\nContenido:");
        long total = raf.length() / TAMANO_REGISTRO;
        for (int i = 0; i < total; i++) leerRegistro(raf, i);
    }

    /** Corta o rellena con espacios para que el texto mida exactamente LARGO_NOMBRE. */
    static String ajustar(String s) {
        if (s.length() > LARGO_NOMBRE) return s.substring(0, LARGO_NOMBRE);
        return String.format("%-" + LARGO_NOMBRE + "s", s);
    }
}
