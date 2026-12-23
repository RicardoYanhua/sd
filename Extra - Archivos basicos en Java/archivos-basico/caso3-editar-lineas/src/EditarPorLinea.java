import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * CASO 3 · EDITAR un archivo LÍNEA POR LÍNEA.
 *
 * Un archivo de texto NO se puede editar "en el medio" como en el Bloc de notas:
 * si una línea cambia de largo, todo lo que viene después se tiene que mover.
 * Por eso la técnica normal es:
 *
 *      1) LEER todas las líneas a una lista en memoria
 *      2) MODIFICAR la lista (cambiar, insertar, borrar)
 *      3) REESCRIBIR el archivo completo con la lista
 *
 * La única excepción es AGREGAR AL FINAL, que sí se hace directo (modo append).
 * Para archivos muy grandes se usa un archivo temporal (ver el último método).
 *
 * Uso: java -cp bin EditarPorLinea
 */
public class EditarPorLinea {

    static final File ARCHIVO = new File("tareas.txt");

    public static void main(String[] args) throws IOException {
        // Archivo inicial
        escribirLineas(List.of(
                "Estudiar sockets TCP",
                "Terminar laboratorio de RMI",
                "Leer sobre relojes lógicos",
                "",
                "Preparar exposición de P2P"));
        mostrar("ARCHIVO INICIAL");

        // 1) Agregar al final (no hace falta leer nada)
        titulo("1) Agregar al final");
        agregarAlFinal("Repasar para el examen");
        mostrar();

        // 2) Modificar la línea 2
        titulo("2) Modificar la línea 2");
        modificarLinea(2, "Terminar laboratorio de RMI (casos 1 al 4)");
        mostrar();

        // 3) Insertar una línea nueva en la posición 1 (todas las demás bajan)
        titulo("3) Insertar en la línea 1");
        insertarLinea(1, "== LISTA DE TAREAS ==");
        mostrar();

        // 4) Eliminar la línea 4
        titulo("4) Eliminar la línea 4");
        eliminarLinea(4);
        mostrar();

        // 5) Eliminar todas las líneas vacías
        titulo("5) Eliminar líneas vacías");
        eliminarLineasVacias();
        mostrar();

        // 6) Reemplazar un texto en todas las líneas
        titulo("6) Reemplazar 'Estudiar' por 'Practicar'");
        reemplazarEnTodas("Estudiar", "Practicar");
        mostrar();

        // 7) Numerar las líneas
        titulo("7) Numerar las líneas");
        numerarLineas();
        mostrar();

        // 8) Editar un archivo grande sin cargarlo entero: archivo temporal
        titulo("8) Marcar como hecha (con archivo temporal)");
        marcarComoHechaConTemporal("Practicar");
        mostrar();
    }

    // ===================== Lectura y escritura completas =====================

    /** Lee todas las líneas del archivo a una lista que SÍ se puede modificar (ArrayList). */
    static List<String> leerLineas() throws IOException {
        List<String> lineas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }
        }
        return lineas;
        // Equivalente moderno en una línea:  new ArrayList<>(Files.readAllLines(ARCHIVO.toPath()))
    }

    /** Reescribe el archivo COMPLETO con las líneas de la lista (sobrescribe lo anterior). */
    static void escribirLineas(List<String> lineas) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO, StandardCharsets.UTF_8))) {
            for (String linea : lineas) {
                bw.write(linea);
                bw.newLine();
            }
        }
    }

    // ===================== Operaciones de edición =====================

    /** FileWriter con "true" = modo append: escribe al final sin borrar nada. */
    static void agregarAlFinal(String texto) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO, StandardCharsets.UTF_8, true))) {
            bw.write(texto);
            bw.newLine();
        }
    }

    /** numero empieza en 1 (como lo ve una persona); la lista empieza en 0. */
    static void modificarLinea(int numero, String nuevoTexto) throws IOException {
        List<String> lineas = leerLineas();
        validar(numero, lineas.size());
        lineas.set(numero - 1, nuevoTexto);
        escribirLineas(lineas);
    }

    static void insertarLinea(int numero, String texto) throws IOException {
        List<String> lineas = leerLineas();
        if (numero < 1 || numero > lineas.size() + 1)
            throw new IllegalArgumentException("Posición inválida: " + numero);
        lineas.add(numero - 1, texto);          // add(indice, valor) desplaza las siguientes
        escribirLineas(lineas);
    }

    static void eliminarLinea(int numero) throws IOException {
        List<String> lineas = leerLineas();
        validar(numero, lineas.size());
        String borrada = lineas.remove(numero - 1);
        System.out.println("   (se eliminó: \"" + borrada + "\")");
        escribirLineas(lineas);
    }

    static void eliminarLineasVacias() throws IOException {
        List<String> lineas = leerLineas();
        lineas.removeIf(l -> l.isBlank());      // isBlank: vacía o solo espacios
        escribirLineas(lineas);
    }

    static void reemplazarEnTodas(String buscar, String reemplazo) throws IOException {
        List<String> lineas = leerLineas();
        int cambios = 0;
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).contains(buscar)) {
                lineas.set(i, lineas.get(i).replace(buscar, reemplazo));
                cambios++;
            }
        }
        System.out.println("   (" + cambios + " líneas modificadas)");
        escribirLineas(lineas);
    }

    static void numerarLineas() throws IOException {
        List<String> lineas = leerLineas();
        for (int i = 0; i < lineas.size(); i++) {
            lineas.set(i, (i + 1) + ". " + lineas.get(i));
        }
        escribirLineas(lineas);
    }

    /**
     * Técnica para archivos GRANDES (que no caben en memoria):
     * se lee línea por línea, se escribe cada línea (modificada o no) en un archivo
     * temporal y al final el temporal reemplaza al original.
     * Si el programa falla a la mitad, el original queda intacto.
     */
    static void marcarComoHechaConTemporal(String palabra) throws IOException {
        File temporal = new File(ARCHIVO.getPath() + ".tmp");
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO, StandardCharsets.UTF_8));
             BufferedWriter bw = new BufferedWriter(new FileWriter(temporal, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.contains(palabra)) linea = linea + "  [HECHO]";
                bw.write(linea);
                bw.newLine();
            }
        }
        // Reemplazar el original por el temporal
        Files.move(temporal.toPath(), ARCHIVO.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    // ===================== Utilidades =====================

    static void validar(int numero, int total) {
        if (numero < 1 || numero > total)
            throw new IllegalArgumentException("La línea " + numero + " no existe (el archivo tiene " + total + ")");
    }

    static void titulo(String titulo) {
        System.out.println("\n--- " + titulo + " ---");
    }

    static void mostrar(String titulo) throws IOException {
        titulo(titulo);
        mostrar();
    }

    static void mostrar() throws IOException {
        List<String> lineas = leerLineas();
        for (int i = 0; i < lineas.size(); i++) {
            System.out.printf("  %2d | %s%n", i + 1, lineas.get(i));
        }
    }
}
