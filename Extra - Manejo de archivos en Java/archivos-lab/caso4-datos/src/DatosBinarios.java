import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * CASO 4 · Datos primitivos en binario: DataOutputStream y DataInputStream.
 *
 * Con FileOutputStream solo se escriben bytes. DataOutputStream "decora" el flujo
 * y permite escribir tipos de Java directamente, en un formato binario fijo:
 *
 *   writeInt(x)     -> 4 bytes        readInt()
 *   writeLong(x)    -> 8 bytes        readLong()
 *   writeDouble(x)  -> 8 bytes        readDouble()
 *   writeBoolean(x) -> 1 byte         readBoolean()
 *   writeUTF(s)     -> 2 bytes de longitud + texto en UTF-8 modificado   readUTF()
 *
 * El formato es big-endian (orden de red), el mismo en Windows, Linux o Mac:
 * por eso DataInput/DataOutput se usan también para protocolos por sockets (ver caso 8).
 *
 * REGLA DE ORO: se debe leer EN EL MISMO ORDEN Y CON LOS MISMOS TIPOS con que se escribió.
 *
 * Uso: java -cp bin DatosBinarios
 */
public class DatosBinarios {

    public static void main(String[] args) throws IOException {
        String archivo = "estudiantes.dat";

        escribir(archivo);
        leerConContador(archivo);
        leerHastaEOF(archivo);
        errorDeOrden(archivo);
    }

    static void escribir(String archivo) throws IOException {
        int[]    codigos  = {2021001, 2021002, 2021003};
        String[] nombres  = {"Ana Torres", "Luis Ramírez", "María Núñez"};
        double[] promedio = {15.33, 11.0, 19.0};
        boolean[] becado  = {false, false, true};

        // Cadena de decoradores: Data -> Buffered -> File
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(archivo)))) {

            out.writeInt(codigos.length);            // cabecera: cuántos registros vienen
            for (int i = 0; i < codigos.length; i++) {
                out.writeInt(codigos[i]);
                out.writeUTF(nombres[i]);
                out.writeDouble(promedio[i]);
                out.writeBoolean(becado[i]);
            }
            System.out.println("Escritos " + codigos.length + " registros; " + out.size() + " bytes en " + archivo);
        }
    }

    /** Forma 1: el archivo dice cuántos registros tiene (la cabecera). */
    static void leerConContador(String archivo) throws IOException {
        System.out.println("\n[lectura con cabecera]");
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            int n = in.readInt();
            for (int i = 0; i < n; i++) {
                int codigo = in.readInt();
                String nombre = in.readUTF();
                double prom = in.readDouble();
                boolean becado = in.readBoolean();
                System.out.printf("  %d  %-14s %6.2f  becado=%b%n", codigo, nombre, prom, becado);
            }
        }
    }

    /**
     * Forma 2: leer hasta que se acabe el archivo.
     * Los métodos readXxx() NO devuelven -1: al llegar al final lanzan EOFException.
     */
    static void leerHastaEOF(String archivo) throws IOException {
        System.out.println("\n[lectura hasta EOFException]");
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            in.readInt();                                // saltamos la cabecera
            int leidos = 0;
            while (true) {
                try {
                    int codigo = in.readInt();
                    String nombre = in.readUTF();
                    in.readDouble();
                    in.readBoolean();
                    System.out.println("  leído: " + codigo + " " + nombre);
                    leidos++;
                } catch (EOFException fin) {
                    System.out.println("  Fin de archivo alcanzado. Registros: " + leidos);
                    break;
                }
            }
        }
    }

    /** Qué pasa si se lee con el tipo equivocado: no hay error, pero los datos salen sin sentido. */
    static void errorDeOrden(String archivo) throws IOException {
        System.out.println("\n[error de orden] leyendo la cabecera como double en vez de int:");
        try (DataInputStream in = new DataInputStream(new FileInputStream(archivo))) {
            double basura = in.readDouble();             // lee 8 bytes: la cabecera + parte del 1er código
            System.out.println("  valor leído = " + basura + "  <- ¡sin sentido! El binario no tiene 'etiquetas' de tipo.");
        }
    }
}
