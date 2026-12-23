import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/**
 * CASO 5 · ELIMINAR archivos y carpetas (y vaciar su contenido).
 *
 * ATENCIÓN: borrar desde Java NO envía a la Papelera de reciclaje. Es definitivo.
 * Por eso este programa solo trabaja dentro de la carpeta "zona_borrado", que él mismo crea.
 *
 *   File.delete()          -> devuelve true/false, no dice POR QUÉ falló
 *   Files.delete()         -> lanza una excepción que explica el motivo
 *   Files.deleteIfExists() -> no falla si el archivo no existe
 *
 * Uso: java -cp bin EliminarArchivos
 */
public class EliminarArchivos {

    static final File ZONA = new File("zona_borrado");

    public static void main(String[] args) throws IOException {
        prepararArchivos();
        listar("ANTES DE BORRAR");

        // 1) File.delete(): sencillo, pero solo responde true o false
        File a = new File(ZONA, "a.txt");
        System.out.println("\n1) File.delete a.txt -> " + a.delete());
        System.out.println("   otra vez (ya no existe) -> " + a.delete() + "   <- no explica el motivo");

        // 2) Files.delete(): lanza excepción con el motivo
        Path b = Path.of(ZONA.getPath(), "b.txt");
        Files.delete(b);
        System.out.println("\n2) Files.delete b.txt -> borrado");
        try {
            Files.delete(b);
        } catch (NoSuchFileException e) {
            System.out.println("   otra vez -> NoSuchFileException: " + e.getFile());
        }

        // 3) Files.deleteIfExists(): sin excepción si no existe
        System.out.println("\n3) deleteIfExists c.txt -> " + Files.deleteIfExists(Path.of(ZONA.getPath(), "c.txt")));
        System.out.println("   deleteIfExists c.txt otra vez -> " + Files.deleteIfExists(Path.of(ZONA.getPath(), "c.txt")));

        // 4) Borrar solo los archivos con cierta extensión
        System.out.println("\n4) Borrar todos los .log:");
        File[] logs = ZONA.listFiles((carpeta, nombre) -> nombre.endsWith(".log"));
        if (logs != null) {
            for (File f : logs) System.out.println("   " + f.getName() + " -> " + f.delete());
        }

        // 5) Vaciar el contenido SIN borrar el archivo (queda con 0 bytes)
        File datos = new File(ZONA, "datos.txt");
        System.out.println("\n5) Vaciar datos.txt: antes " + datos.length() + " bytes");
        new FileWriter(datos, StandardCharsets.UTF_8).close();     // abrir sin "append" y cerrar = vaciar
        System.out.println("   después " + datos.length() + " bytes (el archivo sigue existiendo: " + datos.exists() + ")");

        // 6) Recortar un archivo a cierto tamaño (borrar el final)
        File largo = new File(ZONA, "largo.txt");
        try (RandomAccessFile raf = new RandomAccessFile(largo, "rw")) {
            System.out.println("\n6) Recortar largo.txt de " + raf.length() + " a 10 bytes");
            raf.setLength(10);
        }
        System.out.println("   contenido ahora: \"" + Files.readString(largo.toPath()) + "\"");

        // 7) Una carpeta con archivos NO se puede borrar directamente
        File sub = new File(ZONA, "subcarpeta");
        System.out.println("\n7) File.delete subcarpeta (con archivos) -> " + sub.delete());
        try {
            Files.delete(sub.toPath());
        } catch (DirectoryNotEmptyException e) {
            System.out.println("   Files.delete -> DirectoryNotEmptyException: la carpeta no está vacía");
        }

        listar("ANTES DEL BORRADO RECURSIVO");

        // 8) Borrado recursivo: primero el contenido, después la carpeta
        System.out.println("\n8) Borrado recursivo de toda la zona:");
        borrarRecursivo(ZONA);
        System.out.println("   ¿Existe zona_borrado? " + ZONA.exists());

        // 9) Borrar al terminar el programa (útil para archivos temporales)
        File temporal = File.createTempFile("demo", ".tmp");       // se crea en la carpeta temporal del sistema
        temporal.deleteOnExit();
        System.out.println("\n9) Temporal creado: " + temporal.getName() + " (se borrará solo al terminar el programa)");
    }

    /** Recorre la carpeta: si encuentra otra carpeta, entra en ella; borra de adentro hacia afuera. */
    static void borrarRecursivo(File f) {
        File[] hijos = f.listFiles();             // null si f es un archivo
        if (hijos != null) {
            for (File h : hijos) borrarRecursivo(h);
        }
        System.out.println("   borrando " + f.getPath() + " -> " + f.delete());
    }

    static void prepararArchivos() throws IOException {
        new File(ZONA, "subcarpeta/interna").mkdirs();
        String[] nombres = {"a.txt", "b.txt", "c.txt", "datos.txt", "error.log", "acceso.log",
                "subcarpeta/x.txt", "subcarpeta/interna/y.txt"};
        for (String n : nombres) {
            try (FileWriter fw = new FileWriter(new File(ZONA, n), StandardCharsets.UTF_8)) {
                fw.write("contenido de " + n + "\n");
            }
        }
        try (FileWriter fw = new FileWriter(new File(ZONA, "largo.txt"), StandardCharsets.UTF_8)) {
            fw.write("0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ");
        }
    }

    static void listar(String titulo) {
        System.out.println("\n--- " + titulo + " ---");
        listar(ZONA, "  ");
    }

    static void listar(File carpeta, String sangria) {
        File[] hijos = carpeta.listFiles();
        if (hijos == null) return;
        java.util.Arrays.sort(hijos);
        for (File h : hijos) {
            System.out.println(sangria + (h.isDirectory() ? "[D] " + h.getName() : h.getName() + " (" + h.length() + " B)"));
            if (h.isDirectory()) listar(h, sangria + "    ");
        }
    }
}
