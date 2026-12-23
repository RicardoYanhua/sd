import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * CASO 1 · CREAR archivos y carpetas.
 *
 * Hay varias formas de crear un archivo en Java. Todas trabajan dentro de la
 * carpeta "practica" para no tocar nada más de tu computadora.
 *
 *   1) File.createNewFile()  -> crea un archivo VACÍO; devuelve false si ya existía.
 *   2) new FileWriter(...)   -> crea el archivo y escribe; si existía, lo SOBRESCRIBE.
 *   3) Files.createFile()    -> (API moderna) lanza excepción si ya existía.
 *   4) Files.writeString()   -> crea y escribe en una sola línea.
 *
 * Uso: java -cp bin CrearArchivos
 */
public class CrearArchivos {

    public static void main(String[] args) throws IOException {

        // ---------- 0) Crear la carpeta de trabajo ----------
        File carpeta = new File("practica");
        if (carpeta.mkdir()) {                      // mkdir crea UNA carpeta; mkdirs crea también las padres
            System.out.println("Carpeta creada: " + carpeta.getAbsolutePath());
        } else {
            System.out.println("La carpeta ya existía: " + carpeta.getAbsolutePath());
        }

        // ---------- 1) File.createNewFile(): archivo vacío ----------
        File vacio = new File(carpeta, "vacio.txt");
        boolean creado = vacio.createNewFile();
        System.out.println("\n1) createNewFile vacio.txt -> " + (creado ? "creado" : "ya existía (no se toca)"));
        System.out.println("   tamaño: " + vacio.length() + " bytes");

        // ---------- 2) FileWriter: crear y escribir (sobrescribe) ----------
        File notas = new File(carpeta, "notas.txt");
        // try-with-resources: cierra el archivo automáticamente al terminar
        try (FileWriter fw = new FileWriter(notas, StandardCharsets.UTF_8)) {
            fw.write("Primera línea del archivo\n");
            fw.write("Segunda línea\n");
            fw.write("Tercera línea\n");
        }
        System.out.println("\n2) FileWriter notas.txt -> creado con " + notas.length() + " bytes");
        System.out.println("   (si ejecutas otra vez, el contenido se reemplaza, no se duplica)");

        // ---------- 3) Files.createFile(): falla si ya existe ----------
        Path moderno = Path.of("practica", "moderno.txt");
        try {
            Files.createFile(moderno);
            System.out.println("\n3) Files.createFile moderno.txt -> creado");
        } catch (FileAlreadyExistsException e) {
            System.out.println("\n3) Files.createFile -> FileAlreadyExistsException: " + e.getFile());
        }

        // ---------- 4) Files.writeString(): crear + escribir en una línea ----------
        Path saludo = Path.of("practica", "saludo.txt");
        Files.writeString(saludo, "Hola desde Files.writeString\n", StandardCharsets.UTF_8);
        System.out.println("\n4) Files.writeString saludo.txt -> " + Files.size(saludo) + " bytes");

        // ---------- 5) Crear varios archivos numerados ----------
        System.out.println("\n5) Creando 5 archivos numerados:");
        for (int i = 1; i <= 5; i++) {
            File f = new File(carpeta, String.format("reporte_%02d.txt", i));   // reporte_01.txt, reporte_02.txt...
            try (FileWriter fw = new FileWriter(f, StandardCharsets.UTF_8)) {
                fw.write("Reporte número " + i + "\n");
            }
            System.out.println("   " + f.getName());
        }

        // ---------- 6) Crear un archivo dentro de subcarpetas que aún no existen ----------
        File profundo = new File(carpeta, "2026/diciembre/semana16/registro.txt");
        profundo.getParentFile().mkdirs();          // primero hay que crear las carpetas padre
        profundo.createNewFile();
        System.out.println("\n6) Creado en subcarpetas: " + profundo.getPath());

        // ---------- 7) Comprobar lo que hay ----------
        System.out.println("\nContenido de 'practica':");
        String[] nombres = carpeta.list();
        if (nombres != null) {
            java.util.Arrays.sort(nombres);
            for (String n : nombres) {
                File f = new File(carpeta, n);
                System.out.printf("   %-18s %s%n", n, f.isDirectory() ? "[carpeta]" : f.length() + " bytes");
            }
        }
    }
}
