
package Semana1.lab1_Files;

import java.nio.file.Path;
import java.nio.file.Paths;

public class PathOperations {
    
    // convierte un objeto de tipo paht que permite tener acceso a metodos
    public static Path crearPath(String cadena){
        Path ruta = Paths.get(cadena);
        return ruta;
    }

    // Muestra las partes de una ruta: nombre del archivo, carpeta padre, raíz, etc.
    public static void extraerInformacionPath(Path ruta){
        System.out.println("Cadena: \t"+ruta.toString());
        System.out.println("Archivo: \t"+ruta.getFileName());
        System.out.println("Nombre(0): \t"+ruta.getName(0));
        System.out.println("Nro Nombres: \t"+ruta.getNameCount());
        System.out.println("Subruta (0,2): \t"+ruta.subpath(0, 2));
        System.out.println("Ruta Padre: \t"+ruta.getParent());
        System.out.println("Raiz Ruta: \t"+ruta.getRoot());   
        System.out.println("===================================");
    }   
    
    // Muestra la ruta completa (absoluta) a partir de una ruta relativa.
    public static void obtenerAbsolutePath(String cadena){
        Path path = Paths.get(cadena);
        Path absPath = path.toAbsolutePath();
        System.out.println("Absolute Path is: "+absPath);
        System.out.println("==================================");
    }
    // Prueba los métodos con rutas de ejemplo.
    public static void main(String[] args) {
        //Path rutaActual = crearPath("C:\\Ejem\\poder\\texto1.txt");
        Path rutaActual = crearPath("Semana1.lab1_Files/texto.txt");
        extraerInformacionPath(rutaActual);
        
        // el absolute paht lo trata de completar
        obtenerAbsolutePath("\\tmp\\fotos");
        // obtenemos el absolute path de la ruta actual
        obtenerAbsolutePath(rutaActual.toString());
    }    
}
