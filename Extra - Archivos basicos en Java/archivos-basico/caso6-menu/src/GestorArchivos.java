import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * CASO 6 · GESTOR DE ARCHIVOS con menú en consola.
 *
 * Junta todo lo de los casos anteriores en un programa interactivo:
 * crear, listar, ver, editar por línea, editar por carácter, buscar y reemplazar,
 * renombrar y eliminar archivos de texto.
 *
 * Trabaja solo dentro de la carpeta "mis_archivos" (la crea si no existe).
 *
 * Uso: java -cp bin GestorArchivos
 */
public class GestorArchivos {

    static final File CARPETA = new File("mis_archivos");
    static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        CARPETA.mkdirs();
        System.out.println("Gestor de archivos · carpeta de trabajo: " + CARPETA.getAbsolutePath());

        while (true) {
            System.out.println("""

                    ========== MENÚ ==========
                     1. Crear archivo
                     2. Listar archivos
                     3. Ver archivo
                     4. Agregar línea al final
                     5. Editar una línea
                     6. Insertar una línea
                     7. Eliminar una línea
                     8. Editar un carácter (línea y columna)
                     9. Buscar y reemplazar texto
                    10. Renombrar archivo
                    11. Eliminar archivo
                     0. Salir
                    ==========================""");
            int opcion = pedirNumero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> crear();
                    case 2 -> listar();
                    case 3 -> ver(pedirArchivoExistente());
                    case 4 -> agregarLinea();
                    case 5 -> editarLinea();
                    case 6 -> insertarLinea();
                    case 7 -> eliminarLinea();
                    case 8 -> editarCaracter();
                    case 9 -> buscarYReemplazar();
                    case 10 -> renombrar();
                    case 11 -> eliminarArchivo();
                    case 0 -> { System.out.println("¡Hasta luego!"); return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IOException e) {
                // Errores de entrada/salida: permisos, disco lleno, archivo bloqueado...
                System.out.println("Error de archivo: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                // Errores del usuario: línea que no existe, nombre inválido...
                System.out.println("Atención: " + e.getMessage());
            }
        }
    }

    // ===================== Opciones del menú =====================

    static void crear() throws IOException {
        File f = archivo(pedirTexto("Nombre del nuevo archivo: "));
        if (f.exists()) throw new IllegalArgumentException("Ya existe " + f.getName());
        System.out.println("Escribe el contenido. Una línea vacía termina:");
        List<String> lineas = new ArrayList<>();
        while (true) {
            String l = pedirTexto("> ");
            if (l.isEmpty()) break;
            lineas.add(l);
        }
        escribirLineas(f, lineas);
        System.out.println("Creado " + f.getName() + " con " + lineas.size() + " líneas.");
    }

    static void listar() {
        File[] archivos = CARPETA.listFiles(File::isFile);
        if (archivos == null || archivos.length == 0) {
            System.out.println("(la carpeta está vacía)");
            return;
        }
        Arrays.sort(archivos);
        System.out.println("Archivos en " + CARPETA.getName() + ":");
        for (File f : archivos) {
            System.out.printf("  %-25s %6d bytes%n", f.getName(), f.length());
        }
    }

    static void ver(File f) throws IOException {
        List<String> lineas = leerLineas(f);
        System.out.println("---- " + f.getName() + " (" + lineas.size() + " líneas) ----");
        for (int i = 0; i < lineas.size(); i++) {
            System.out.printf("%3d | %s%n", i + 1, lineas.get(i));
        }
        System.out.println("----");
    }

    static void agregarLinea() throws IOException {
        File f = pedirArchivoExistente();
        String texto = pedirTexto("Texto a agregar: ");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, StandardCharsets.UTF_8, true))) {   // true = append
            bw.write(texto);
            bw.newLine();
        }
        ver(f);
    }

    static void editarLinea() throws IOException {
        File f = pedirArchivoExistente();
        ver(f);
        List<String> lineas = leerLineas(f);
        int n = pedirLinea(lineas.size());
        System.out.println("Actual: " + lineas.get(n - 1));
        lineas.set(n - 1, pedirTexto("Nuevo texto: "));
        escribirLineas(f, lineas);
        ver(f);
    }

    static void insertarLinea() throws IOException {
        File f = pedirArchivoExistente();
        ver(f);
        List<String> lineas = leerLineas(f);
        int n = pedirNumero("Insertar en la posición (1.." + (lineas.size() + 1) + "): ");
        if (n < 1 || n > lineas.size() + 1) throw new IllegalArgumentException("Posición inválida");
        lineas.add(n - 1, pedirTexto("Texto: "));
        escribirLineas(f, lineas);
        ver(f);
    }

    static void eliminarLinea() throws IOException {
        File f = pedirArchivoExistente();
        ver(f);
        List<String> lineas = leerLineas(f);
        int n = pedirLinea(lineas.size());
        System.out.println("Eliminada: " + lineas.remove(n - 1));
        escribirLineas(f, lineas);
        ver(f);
    }

    static void editarCaracter() throws IOException {
        File f = pedirArchivoExistente();
        ver(f);
        List<String> lineas = leerLineas(f);
        int n = pedirLinea(lineas.size());
        String linea = lineas.get(n - 1);
        if (linea.isEmpty()) throw new IllegalArgumentException("La línea está vacía");

        // Regla con números de columna para ubicarse
        StringBuilder regla = new StringBuilder();
        for (int i = 1; i <= linea.length(); i++) regla.append(i % 10);
        System.out.println("  " + linea + "\n  " + regla);

        int col = pedirNumero("Columna (1.." + linea.length() + "): ");
        if (col < 1 || col > linea.length()) throw new IllegalArgumentException("Columna inválida");
        System.out.println("Carácter actual: '" + linea.charAt(col - 1) + "'");
        String nuevo = pedirTexto("Nuevo carácter (vacío = borrarlo): ");

        StringBuilder sb = new StringBuilder(linea);
        if (nuevo.isEmpty()) sb.deleteCharAt(col - 1);       // eliminar el carácter
        else sb.setCharAt(col - 1, nuevo.charAt(0));          // reemplazarlo por el primero que se escribió
        lineas.set(n - 1, sb.toString());
        escribirLineas(f, lineas);
        ver(f);
    }

    static void buscarYReemplazar() throws IOException {
        File f = pedirArchivoExistente();
        String buscar = pedirTexto("Buscar: ");
        if (buscar.isEmpty()) throw new IllegalArgumentException("El texto a buscar no puede estar vacío");
        String reemplazo = pedirTexto("Reemplazar por: ");
        List<String> lineas = leerLineas(f);
        int veces = 0;
        for (int i = 0; i < lineas.size(); i++) {
            String l = lineas.get(i);
            int desde = 0;
            while ((desde = l.indexOf(buscar, desde)) != -1) { veces++; desde += buscar.length(); }
            lineas.set(i, l.replace(buscar, reemplazo));
        }
        escribirLineas(f, lineas);
        System.out.println(veces + " reemplazos.");
        ver(f);
    }

    static void renombrar() {
        File f = pedirArchivoExistente();
        File nuevo = archivo(pedirTexto("Nuevo nombre: "));
        if (nuevo.exists()) throw new IllegalArgumentException("Ya existe " + nuevo.getName());
        System.out.println(f.renameTo(nuevo) ? "Renombrado a " + nuevo.getName() : "No se pudo renombrar");
    }

    static void eliminarArchivo() {
        File f = pedirArchivoExistente();
        // Borrar es definitivo (no va a la Papelera): pedimos confirmación
        String r = pedirTexto("¿Seguro que quieres eliminar " + f.getName() + "? (s/n): ");
        if (r.equalsIgnoreCase("s")) {
            System.out.println(f.delete() ? "Eliminado." : "No se pudo eliminar (¿está abierto en otro programa?)");
        } else {
            System.out.println("Cancelado.");
        }
    }

    // ===================== Lectura y escritura =====================

    static List<String> leerLineas(File f) throws IOException {
        List<String> lineas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            String l;
            while ((l = br.readLine()) != null) lineas.add(l);
        }
        return lineas;
    }

    static void escribirLineas(File f, List<String> lineas) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, StandardCharsets.UTF_8))) {
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
    }

    // ===================== Entrada del usuario =====================

    /**
     * Convierte el nombre que escribe el usuario en un File dentro de CARPETA.
     * Se rechazan rutas ("../", "C:\...") para que el programa no salga de su carpeta.
     */
    static File archivo(String nombre) {
        if (nombre.isBlank() || nombre.contains("/") || nombre.contains("\\") || nombre.contains("..") || nombre.contains(":"))
            throw new IllegalArgumentException("Nombre inválido: usa solo un nombre, sin carpetas");
        if (!nombre.contains(".")) nombre += ".txt";        // extensión por defecto
        return new File(CARPETA, nombre);
    }

    static File pedirArchivoExistente() {
        listar();
        File f = archivo(pedirTexto("Archivo: "));
        if (!f.isFile()) throw new IllegalArgumentException("No existe " + f.getName());
        return f;
    }

    static int pedirLinea(int total) {
        if (total == 0) throw new IllegalArgumentException("El archivo está vacío");
        int n = pedirNumero("Número de línea (1.." + total + "): ");
        if (n < 1 || n > total) throw new IllegalArgumentException("La línea " + n + " no existe");
        return n;
    }

    static String pedirTexto(String mensaje) {
        System.out.print(mensaje);
        if (!teclado.hasNextLine()) System.exit(0);          // fin de la entrada (Ctrl+Z / Ctrl+D)
        return teclado.nextLine();
    }

    static int pedirNumero(String mensaje) {
        while (true) {
            String s = pedirTexto(mensaje).trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número.");
            }
        }
    }
}
