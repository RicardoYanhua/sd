import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * CASO 2 · LEER un archivo de texto de distintas formas.
 *
 *   a) Línea por línea  -> BufferedReader.readLine()
 *   b) Carácter por carácter -> FileReader.read()
 *   c) Todo de una vez  -> Files.readString() / Files.readAllLines()
 *   d) Por palabras     -> Scanner
 *
 * Uso: java -cp bin LeerArchivos
 */
public class LeerArchivos {

    static final String ARCHIVO = "lectura.txt";

    public static void main(String[] args) throws IOException {
        crearArchivoDeEjemplo();

        leerLineaPorLinea();
        leerCaracterPorCaracter();
        leerTodoDeUnaVez();
        leerPorPalabras();
        buscarPalabra("nodo");
    }

    static void crearArchivoDeEjemplo() throws IOException {
        try (FileWriter fw = new FileWriter(ARCHIVO, StandardCharsets.UTF_8)) {
            fw.write("Un sistema distribuido tiene varios nodos.\n");
            fw.write("Cada nodo es una computadora.\n");
            fw.write("\n");
            fw.write("Los nodos se comunican por la red.\n");
        }
    }

    /** a) readLine() devuelve la línea sin el salto de línea, o null al llegar al final. */
    static void leerLineaPorLinea() throws IOException {
        System.out.println("a) LÍNEA POR LÍNEA");
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO, StandardCharsets.UTF_8))) {
            String linea;
            int numero = 1;
            while ((linea = br.readLine()) != null) {
                System.out.printf("   %d: %s%n", numero, linea);
                numero++;
            }
        }
    }

    /**
     * b) read() devuelve UN carácter como int, o -1 al final.
     *    Así se puede contar, filtrar o transformar cada letra.
     */
    static void leerCaracterPorCaracter() throws IOException {
        System.out.println("\nb) CARÁCTER POR CARÁCTER (primera línea, separando cada letra)");
        int letras = 0, vocales = 0, espacios = 0, saltos = 0;
        try (FileReader fr = new FileReader(ARCHIVO, StandardCharsets.UTF_8)) {
            int c;
            boolean primeraLinea = true;
            System.out.print("   ");
            while ((c = fr.read()) != -1) {
                char ch = (char) c;
                if (primeraLinea) {
                    if (ch == '\n') { primeraLinea = false; System.out.println(); }
                    else System.out.print("[" + ch + "]");
                }
                if (Character.isLetter(ch)) letras++;
                if ("aeiouáéíóúAEIOUÁÉÍÓÚ".indexOf(ch) >= 0) vocales++;
                if (ch == ' ') espacios++;
                if (ch == '\n') saltos++;
            }
        }
        System.out.printf("   letras=%d  vocales=%d  espacios=%d  saltos de línea=%d%n", letras, vocales, espacios, saltos);
    }

    /** c) Útil para archivos pequeños: se carga todo en memoria. */
    static void leerTodoDeUnaVez() throws IOException {
        System.out.println("\nc) TODO DE UNA VEZ");
        String texto = Files.readString(Path.of(ARCHIVO), StandardCharsets.UTF_8);
        System.out.println("   readString -> " + texto.length() + " caracteres");
        List<String> lineas = Files.readAllLines(Path.of(ARCHIVO), StandardCharsets.UTF_8);
        System.out.println("   readAllLines -> " + lineas.size() + " líneas: " + lineas);
    }

    /** d) Scanner separa por espacios en blanco: lee palabra por palabra. */
    static void leerPorPalabras() throws IOException {
        System.out.println("\nd) PALABRA POR PALABRA");
        int total = 0;
        try (Scanner sc = new Scanner(new java.io.File(ARCHIVO), StandardCharsets.UTF_8)) {
            System.out.print("   ");
            while (sc.hasNext()) {
                System.out.print(sc.next() + " | ");
                total++;
            }
        }
        System.out.println("\n   total de palabras: " + total);
    }

    /** Buscar en qué líneas aparece una palabra (sin importar mayúsculas). */
    static void buscarPalabra(String palabra) throws IOException {
        System.out.println("\nBUSCAR \"" + palabra + "\"");
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO, StandardCharsets.UTF_8))) {
            String linea;
            int numero = 0, encontradas = 0;
            while ((linea = br.readLine()) != null) {
                numero++;
                int columna = linea.toLowerCase().indexOf(palabra.toLowerCase());
                if (columna >= 0) {
                    System.out.printf("   línea %d, columna %d: %s%n", numero, columna + 1, linea);
                    encontradas++;
                }
            }
            System.out.println("   aparece en " + encontradas + " líneas");
        }
    }
}
