import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * CASO 5 · Serialización: guardar y recuperar OBJETOS con ObjectOutputStream / ObjectInputStream.
 *
 * Serializar = convertir un objeto (con todo lo que contiene: listas, otros objetos...)
 * en una secuencia de bytes. Deserializar = reconstruir el objeto a partir de esos bytes.
 *
 * Es la base de cómo Java RMI envía parámetros por la red, de cómo se guarda el estado
 * de una aplicación y de cómo se "cachean" objetos en disco.
 *
 * Uso: java -cp bin SerializarObjetos
 */
public class SerializarObjetos {

    public static void main(String[] args) throws Exception {
        String archivo = "estudiantes.ser";

        // 1) Crear objetos en memoria
        List<Estudiante> lista = new ArrayList<>();
        Estudiante ana = new Estudiante("2021001", "Ana Torres", "clave123");
        ana.agregarNota(15); ana.agregarNota(17); ana.agregarNota(14);
        Estudiante luis = new Estudiante("2021002", "Luis Ramírez", "secreto");
        luis.agregarNota(11); luis.agregarNota(13);
        lista.add(ana);
        lista.add(luis);

        System.out.println("ORIGINALES (en memoria):");
        lista.forEach(e -> System.out.println("  " + e));

        guardar(lista, archivo);
        List<Estudiante> recuperados = cargar(archivo);

        System.out.println("\nRECUPERADOS (desde el archivo):");
        recuperados.forEach(e -> System.out.println("  " + e));
        System.out.println("\nObserva: la contraseña es 'transient', por eso vuelve como null.");
        System.out.println("¿Es el mismo objeto? " + (lista.get(0) == recuperados.get(0))
                + "  -> la deserialización crea objetos NUEVOS (una copia).");

        objetoNoSerializable();
    }

    /** writeObject guarda el objeto y TODO lo que referencia (el "grafo de objetos"). */
    static void guardar(List<Estudiante> lista, String archivo) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(archivo)))) {
            out.writeObject(lista);
        }
        System.out.println("\nGuardado en " + archivo + " (" + new java.io.File(archivo).length() + " bytes)");
    }

    /**
     * readObject devuelve Object: hay que hacer cast al tipo real.
     * ClassNotFoundException: si el programa que lee no tiene la clase Estudiante.
     */
    @SuppressWarnings("unchecked")
    static List<Estudiante> cargar(String archivo) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            return (List<Estudiante>) in.readObject();
        }
    }

    /** Clase que NO implementa Serializable: intentar guardarla lanza NotSerializableException. */
    static class Conexion {
        String host = "192.168.1.10";
    }

    static void objetoNoSerializable() {
        System.out.println();
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("conexion.ser"))) {
            out.writeObject(new Conexion());
        } catch (NotSerializableException e) {
            System.out.println("[error esperado] NotSerializableException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[error] " + e);
        }
    }
}
