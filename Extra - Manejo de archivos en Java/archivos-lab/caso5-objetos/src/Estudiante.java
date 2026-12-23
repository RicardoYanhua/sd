import java.io.Serializable;
import java.util.ArrayList;

/**
 * Clase que se guardará en un archivo como OBJETO completo.
 *
 * Para poder serializarse debe implementar Serializable (interfaz "marcadora": no tiene métodos).
 * Es el mismo requisito que pide Java RMI para pasar objetos por valor (ver rmi-lab, caso 2).
 */
public class Estudiante implements Serializable {

    /**
     * Versión de la clase. Si cambias los atributos y NO actualizas este número,
     * al leer un archivo viejo Java puede lanzar InvalidClassException.
     */
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String nombre;
    private final ArrayList<Double> notas = new ArrayList<>();   // las colecciones también se serializan

    /** transient = NO se guarda en el archivo. Al leer vuelve con su valor por defecto (null, 0, false). */
    private transient String contrasena;

    public Estudiante(String codigo, String nombre, String contrasena) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.contrasena = contrasena;
    }

    public void agregarNota(double nota) { notas.add(nota); }

    public double promedio() {
        return notas.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    @Override
    public String toString() {
        return String.format("%s %-14s notas=%s prom=%.2f contraseña=%s",
                codigo, nombre, notas, promedio(), contrasena);
    }
}
