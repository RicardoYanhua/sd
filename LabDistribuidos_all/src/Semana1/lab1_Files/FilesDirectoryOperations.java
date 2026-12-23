package Semana1.lab1_Files;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;

public class FilesDirectoryOperations {

    // Convierte un texto en un objeto Path (una ruta).
    public static Path crearPath(String cadena) {
        Path ruta = Paths.get(cadena);
        return ruta;
    }

    // Dice si la ruta existe y si es una carpeta o un archivo.
    public static void existeCarpeta(File file) {
        if (file.exists()) {
            System.out.println("Carpeta existente: " + file.toString());
        } else {
            System.out.println("Carpeta no encontrada");
        }
        if (file.isDirectory()) {
            System.out.println("Es una carpeta");
        }
        if (file.isFile()) {
            System.out.println("Es un archivo");
        }
    }

    // Muestra los nombres de lo que hay dentro de una carpeta.
    public static void listarContenido(File file) {
        String[] listado = file.list();
        if (listado == null || listado.length == 0) {
            System.out.println("No hay elementos dentro");
        } else {
            for (int i = 0; i < listado.length; i++) {
                System.out.println(listado[i]);
            }
        }
    }

    // Abre una ventana para elegir una carpeta y muestra lo que hay dentro.
    public static void listarContenidoChooser() {

        JFileChooser selector = new JFileChooser();
        // Solo permite seleccionar carpetas, no archivos.
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int rpta = selector.showOpenDialog(selector);

        if (rpta == JFileChooser.APPROVE_OPTION) {
            File file = selector.getSelectedFile();
            String[] listado = file.list();
            if (listado == null || listado.length == 0) {
                System.out.println("No hay elementos dentro");
            } else {
                for (int i = 0; i < listado.length; i++) {
                    System.out.println(listado[i]);
                }
            }
        }
    }

    // Muestra los datos de un archivo (nombre, tamaño, fechas) o, si es carpeta, su contenido.
    public static void analizaFile(File file) {
        if (file.exists()) {
            if (file.isFile()) {
                System.out.println("Nombre: " + file.getName());
                System.out.println("Su ruta es absoluta: " + file.isAbsolute());
                System.out.println("Ultima modificacion: " + file.lastModified());
                System.out.println("Tamaño: " + file.length());

                // Obtiene los atributos del archivo (fecha de creación, última modificación, último acceso).
                BasicFileAttributes attr = null;
                try {
                    attr = Files.readAttributes(file.toPath(), BasicFileAttributes.class);
                } catch (IOException ex) {
                    System.out.println("Error al obtener atributos del file");
                }

                System.out.println("creationTime: " + attr.creationTime());
                System.out.println("lastAccessTime: " + attr.lastAccessTime());
                System.out.println("lastModifiedTime: " + attr.lastModifiedTime());
            }

            if (file.isDirectory()) {
                String directorio[] = file.list();
                System.out.println("El contenido del directorio es: ");
                for (String valor : directorio) {
                    System.out.println("Elemento: " + valor);
                }
            }
        } else {
            System.out.println(file.getName() + " No existe ");
        }
    }

    // Muestra dónde está el archivo Texto.txt dentro del proyecto.
    public void ruta() {
        System.out.println(this.getClass().getResource("Texto.txt"));
    }

    // Prueba los métodos anteriores con rutas de ejemplo.
    public static void main(String[] args) {
        Path path1 = Paths.get("c:\\Ejem\\fotos");
        Path path2 = Paths.get("c:\\Ejem\\texto1.txt");
        Path path3 = Paths.get("c:\\Ejem");

        //File file = new File("c:\\Ejem\\fotos");
        File file = new File(path1.toString());
        existeCarpeta(file);
        existeCarpeta(new File(path2.toString()));
        listarContenido(new File(path3.toString()));
        // listarContenidoChooser();
        System.out.println("----------actual---------");
        Path rutaActual = crearPath("Semana1.lab1_Files/Texto.txt");
        //Path rutaActual2 = crearPath();
        
        File fileA = new File(rutaActual.toString());
        existeCarpeta(fileA);
        FilesDirectoryOperations f = new FilesDirectoryOperations();
        f.ruta();

        File file3 = new File("C:\\Ejem\\Texto1.txt");
        analizaFile(file3);
    }
}
