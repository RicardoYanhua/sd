import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * CASO 7 · La clase File: administrar archivos y carpetas (no su contenido).
 *
 * Un objeto File representa una RUTA. Crearlo no crea nada en el disco:
 * solo sirve para preguntar (¿existe?, ¿es carpeta?, ¿cuánto pesa?) y para
 * crear, listar, renombrar o borrar.
 *
 * Uso: java -cp bin GestionArchivos
 */
public class GestionArchivos {

    public static void main(String[] args) throws IOException {
        // Rutas: File.separator es "\" en Windows y "/" en Linux. Usar el constructor (padre, hijo) evita problemas.
        File carpeta = new File("almacen");
        File sub = new File(carpeta, "logs");

        // 1) Crear carpetas
        System.out.println("¿Existe 'almacen'? " + carpeta.exists());
        boolean creadas = sub.mkdirs();       // mkdirs crea también las carpetas padre que falten
        System.out.println("mkdirs() -> " + creadas + "  (false si ya existían)");

        // 2) Crear archivos
        File a = new File(carpeta, "nodo1.txt");
        File b = new File(sub, "eventos.log");
        System.out.println("createNewFile nodo1.txt -> " + a.createNewFile());   // false si ya existe
        try (FileOutputStream out = new FileOutputStream(b)) {
            out.write("evento de prueba\n".getBytes());
        }

        // 3) Información
        info(a);
        info(b);
        info(carpeta);

        // 4) Listar una carpeta (recursivo)
        System.out.println("\nÁrbol de " + carpeta.getAbsolutePath() + ":");
        listar(carpeta, "  ");

        // 5) Filtrar: solo los .log
        File[] logs = sub.listFiles((dir, nombre) -> nombre.endsWith(".log"));
        System.out.println("\nArchivos .log encontrados: " + (logs == null ? 0 : logs.length));

        // 6) Renombrar / mover
        File renombrado = new File(carpeta, "nodo1_respaldo.txt");
        if (renombrado.exists()) renombrado.delete();
        System.out.println("renameTo -> " + a.renameTo(renombrado));

        // 7) Borrar: delete() solo borra carpetas VACÍAS, por eso hay que borrar de adentro hacia afuera
        System.out.println("\n¿Borrar todo 'almacen'? Descomenta la línea siguiente para probar.");
        // borrarRecursivo(carpeta);
    }

    static void info(File f) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.printf("%n%s%n  ruta absoluta: %s%n  ¿archivo? %b  ¿carpeta? %b  tamaño: %d bytes%n"
                        + "  lectura=%b escritura=%b  modificado: %s%n",
                f.getName(), f.getAbsolutePath(), f.isFile(), f.isDirectory(), f.length(),
                f.canRead(), f.canWrite(), fmt.format(new Date(f.lastModified())));
    }

    static void listar(File dir, String sangria) {
        File[] hijos = dir.listFiles();       // null si no es carpeta o no hay permiso
        if (hijos == null) return;
        for (File h : hijos) {
            System.out.println(sangria + (h.isDirectory() ? "[D] " : "    ") + h.getName()
                    + (h.isFile() ? "  (" + h.length() + " B)" : ""));
            if (h.isDirectory()) listar(h, sangria + "    ");
        }
    }

    static void borrarRecursivo(File f) {
        File[] hijos = f.listFiles();
        if (hijos != null) for (File h : hijos) borrarRecursivo(h);
        System.out.println("borrando " + f + " -> " + f.delete());
    }
}
