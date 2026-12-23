import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.List;
import java.util.stream.Stream;

/**
 * CASO 7 · La API moderna java.nio.file (Java 7+): Path y Files.
 *
 * Path reemplaza a File, y la clase Files ofrece métodos de una línea para
 * tareas comunes. Además lanza excepciones con mensajes claros
 * (NoSuchFileException, AccessDeniedException...) en vez de devolver false.
 *
 * Al final se calcula el hash SHA-256 de un archivo leyéndolo con FileInputStream:
 * así se verifica que un archivo no cambió o que llegó completo por la red
 * (lo mismo que hace NodoP2P del Laboratorio 3 y el caso 8 de este proyecto).
 *
 * Uso: java -cp bin ArchivosNIO
 */
public class ArchivosNIO {

    public static void main(String[] args) throws Exception {
        Path carpeta = Path.of("nio_demo");
        Files.createDirectories(carpeta);                     // no falla si ya existe

        // 1) Escribir y leer texto en una línea
        Path config = carpeta.resolve("config.properties");   // resolve = "carpeta/config.properties"
        Files.writeString(config, "host=localhost\npuerto=1099\nnodos=3\n", StandardCharsets.UTF_8);
        List<String> lineas = Files.readAllLines(config, StandardCharsets.UTF_8);
        System.out.println("Líneas de " + config + ": " + lineas);

        // 2) Copiar y mover (REPLACE_EXISTING para sobrescribir si ya está)
        Path copia = carpeta.resolve("config_copia.properties");
        Files.copy(config, copia, StandardCopyOption.REPLACE_EXISTING);
        Path movido = carpeta.resolve("respaldo.properties");
        Files.move(copia, movido, StandardCopyOption.REPLACE_EXISTING);   // move también sirve para renombrar

        // 3) Agregar al final del original (APPEND); el respaldo queda como estaba
        Files.writeString(config, "timeout=5000\n", StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);

        // 4) Información
        System.out.println("Tamaño: " + Files.size(config) + " bytes"
                + " | ¿existe? " + Files.exists(config)
                + " | ruta absoluta: " + config.toAbsolutePath());

        // 5) Listar la carpeta
        System.out.println("\nContenido de " + carpeta + ":");
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(carpeta)) {
            for (Path p : ds) System.out.println("  " + p.getFileName() + "  " + Files.size(p) + " B");
        }

        // 6) Recorrer recursivamente y buscar archivos .java desde la carpeta actual
        System.out.println("\nArchivos .java bajo la carpeta actual:");
        try (Stream<Path> todos = Files.walk(Path.of("."))) {   // walk devuelve un Stream: hay que cerrarlo
            todos.filter(p -> p.toString().endsWith(".java"))
                 .forEach(p -> System.out.println("  " + p));
        }

        // 7) Los Path también dan acceso a flujos clásicos
        try (InputStream in = Files.newInputStream(config)) {
            System.out.println("\nPrimer byte de config: '" + (char) in.read() + "'");
        }

        // 8) Hash SHA-256 con FileInputStream
        System.out.println("\nSHA-256 de " + config + ":\n  " + sha256(config.toString()));
        System.out.println("SHA-256 de " + movido + ":\n  " + sha256(movido.toString())
                + "\n  (distinto: la copia se hizo ANTES de agregar 'timeout')");

        // 9) Borrar
        Files.deleteIfExists(movido);
        System.out.println("\nBorrado " + movido);
    }

    /**
     * DigestInputStream es otro decorador: deja pasar los bytes y a la vez los
     * va metiendo en el cálculo del hash. No importa cuánto pese el archivo:
     * se procesa por bloques, sin cargarlo entero en memoria.
     */
    static String sha256(String archivo) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (DigestInputStream in = new DigestInputStream(new FileInputStream(archivo), md)) {
            byte[] buffer = new byte[8192];
            while (in.read(buffer) != -1) { /* solo leer: el digest se actualiza solo */ }
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : md.digest()) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
