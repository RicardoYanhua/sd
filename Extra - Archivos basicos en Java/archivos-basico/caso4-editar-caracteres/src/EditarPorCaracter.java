import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

/**
 * CASO 4 · EDITAR un archivo CARÁCTER POR CARÁCTER.
 *
 * Dos técnicas:
 *
 *  A) Cargar en memoria y reescribir (sirve para TODO tipo de cambio):
 *       FileReader.read() carácter a carácter -> StringBuilder -> modificar -> FileWriter
 *     StringBuilder tiene justo lo que se necesita:
 *       setCharAt(i, c)   reemplazar      insert(i, s)   insertar
 *       deleteCharAt(i)   eliminar        charAt(i)      consultar
 *
 *  B) Editar EN EL SITIO con RandomAccessFile (sin reescribir el archivo):
 *     solo sirve para CAMBIAR un carácter por otro del mismo tamaño
 *     (en UTF-8, letras sin tilde: 1 byte). No sirve para insertar ni borrar.
 *
 * Uso: java -cp bin EditarPorCaracter
 */
public class EditarPorCaracter {

    static final File ARCHIVO = new File("mensaje.txt");

    public static void main(String[] args) throws IOException {
        escribir(new StringBuilder("hola mundo distribuido\nlos nodos se comunican\nfin del mensaje\n"));
        mostrarConPosiciones("ARCHIVO INICIAL (posición de cada carácter de la línea 1)");

        // ---------- Técnica A: en memoria ----------
        titulo("1) Reemplazar el carácter de la posición 0 por 'H'");
        reemplazarEnPosicion(0, 'H');
        mostrar();

        titulo("2) Insertar ',' en la posición 4");
        insertarEnPosicion(4, ",");
        mostrar();

        titulo("3) Eliminar el carácter de la posición 4 (la coma)");
        eliminarEnPosicion(4);
        mostrar();

        titulo("4) Cambiar el carácter de la línea 2, columna 1 por 'L'");
        editarEnLineaColumna(2, 1, 'L');
        mostrar();

        titulo("5) Reemplazar todas las 'o' por '0'");
        reemplazarTodos('o', '0');
        mostrar();

        titulo("6) Eliminar todos los espacios");
        eliminarTodos(' ');
        mostrar();

        // Restauramos un texto legible para los siguientes ejemplos
        escribir(new StringBuilder("hola mundo distribuido\nlos nodos se comunican\nfin del mensaje\n"));

        copiarEnMayusculas(new File("mensaje_MAYUS.txt"));
        System.out.println("\n7) Copiado carácter por carácter a mensaje_MAYUS.txt en mayúsculas:");
        System.out.print(leer(new File("mensaje_MAYUS.txt")).toString().indent(3));

        // ---------- Técnica B: en el sitio ----------
        titulo("8) RandomAccessFile: byte 5 cambiado a 'M' SIN reescribir el archivo");
        editarEnElSitio(5, 'M');
        mostrar();
    }

    // ===================== Leer y escribir =====================

    /** Lee el archivo carácter por carácter y lo guarda en un StringBuilder. */
    static StringBuilder leer(File archivo) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (FileReader fr = new FileReader(archivo, StandardCharsets.UTF_8)) {
            int c;
            while ((c = fr.read()) != -1) {      // read() devuelve el carácter como int, o -1 al final
                sb.append((char) c);
            }
        }
        return sb;
    }

    /** Reescribe el archivo completo con el contenido del StringBuilder. */
    static void escribir(StringBuilder contenido) throws IOException {
        try (FileWriter fw = new FileWriter(ARCHIVO, StandardCharsets.UTF_8)) {
            fw.write(contenido.toString());
        }
    }

    // ===================== Técnica A: operaciones =====================

    static void reemplazarEnPosicion(int pos, char nuevo) throws IOException {
        StringBuilder sb = leer(ARCHIVO);
        validar(pos, sb.length());
        System.out.println("   (antes había '" + sb.charAt(pos) + "')");
        sb.setCharAt(pos, nuevo);
        escribir(sb);
    }

    static void insertarEnPosicion(int pos, String texto) throws IOException {
        StringBuilder sb = leer(ARCHIVO);
        if (pos < 0 || pos > sb.length()) throw new IllegalArgumentException("Posición inválida: " + pos);
        sb.insert(pos, texto);                  // todo lo que sigue se corre a la derecha
        escribir(sb);
    }

    static void eliminarEnPosicion(int pos) throws IOException {
        StringBuilder sb = leer(ARCHIVO);
        validar(pos, sb.length());
        sb.deleteCharAt(pos);                   // todo lo que sigue se corre a la izquierda
        escribir(sb);
    }

    /**
     * Las personas piensan en "línea y columna" (empezando en 1),
     * pero el archivo es una sola fila de caracteres. Hay que convertir:
     * se avanza contando los '\n' hasta llegar a la línea pedida.
     */
    static void editarEnLineaColumna(int linea, int columna, char nuevo) throws IOException {
        StringBuilder sb = leer(ARCHIVO);
        int pos = 0, lineaActual = 1;
        while (lineaActual < linea) {
            int salto = sb.indexOf("\n", pos);
            if (salto == -1) throw new IllegalArgumentException("No existe la línea " + linea);
            pos = salto + 1;
            lineaActual++;
        }
        pos += columna - 1;
        validar(pos, sb.length());
        if (sb.charAt(pos) == '\n') throw new IllegalArgumentException("La línea " + linea + " no tiene columna " + columna);
        System.out.println("   (línea " + linea + ", columna " + columna + " = posición " + pos
                + ", antes había '" + sb.charAt(pos) + "')");
        sb.setCharAt(pos, nuevo);
        escribir(sb);
    }

    static void reemplazarTodos(char viejo, char nuevo) throws IOException {
        StringBuilder sb = leer(ARCHIVO);
        int cambios = 0;
        for (int i = 0; i < sb.length(); i++) {
            if (sb.charAt(i) == viejo) {
                sb.setCharAt(i, nuevo);
                cambios++;
            }
        }
        System.out.println("   (" + cambios + " caracteres cambiados)");
        escribir(sb);
    }

    static void eliminarTodos(char quitar) throws IOException {
        StringBuilder sb = leer(ARCHIVO);
        // Se recorre de ATRÁS hacia ADELANTE: al borrar, los índices siguientes no se desordenan
        for (int i = sb.length() - 1; i >= 0; i--) {
            if (sb.charAt(i) == quitar) sb.deleteCharAt(i);
        }
        escribir(sb);
    }

    /**
     * Copiar transformando: se lee un carácter del origen y se escribe (cambiado) en el destino.
     * No necesita guardar todo en memoria: sirve para archivos de cualquier tamaño.
     */
    static void copiarEnMayusculas(File destino) throws IOException {
        try (FileReader fr = new FileReader(ARCHIVO, StandardCharsets.UTF_8);
             FileWriter fw = new FileWriter(destino, StandardCharsets.UTF_8)) {
            int c;
            while ((c = fr.read()) != -1) {
                fw.write(Character.toUpperCase((char) c));
            }
        }
    }

    // ===================== Técnica B: en el sitio =====================

    /**
     * RandomAccessFile trabaja con BYTES. seek(pos) mueve el "cursor" y write() sobrescribe
     * ese byte. El resto del archivo no se toca: es instantáneo aunque el archivo pese 1 GB.
     * Cuidado: con letras con tilde o ñ (2 bytes en UTF-8) las posiciones no coinciden.
     */
    static void editarEnElSitio(long posicionByte, char nuevo) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "rw")) {
            raf.seek(posicionByte);
            char antes = (char) raf.read();     // read() avanza el cursor...
            raf.seek(posicionByte);             // ...así que volvemos a la misma posición
            raf.write(nuevo);
            System.out.println("   (byte " + posicionByte + ": '" + antes + "' -> '" + nuevo + "')");
        }
    }

    // ===================== Utilidades =====================

    static void validar(int pos, int largo) {
        if (pos < 0 || pos >= largo)
            throw new IllegalArgumentException("Posición " + pos + " fuera del archivo (0.." + (largo - 1) + ")");
    }

    static void titulo(String titulo) {
        System.out.println("\n--- " + titulo + " ---");
    }

    static void mostrar(String titulo) throws IOException {
        titulo(titulo);
        mostrar();
    }

    static void mostrar() throws IOException {
        System.out.print(leer(ARCHIVO).toString().indent(3));
    }

    static void mostrarConPosiciones(String titulo) throws IOException {
        mostrar(titulo);
        StringBuilder sb = leer(ARCHIVO);
        StringBuilder chars = new StringBuilder("   ");
        StringBuilder nums = new StringBuilder("   ");
        for (int i = 0; i < sb.length() && sb.charAt(i) != '\n'; i++) {
            chars.append(String.format("%3s", sb.charAt(i) == ' ' ? "_" : String.valueOf(sb.charAt(i))));
            nums.append(String.format("%3d", i));
        }
        System.out.println(chars);
        System.out.println(nums);
    }
}
