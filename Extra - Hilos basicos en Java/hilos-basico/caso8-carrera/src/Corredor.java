import java.util.List;
import java.util.Random;

/**
 * Cada corredor es una tarea Runnable. Avanza a saltos de tamaño aleatorio
 * y duerme un tiempo aleatorio entre saltos: por eso cada carrera es distinta.
 */
public class Corredor implements Runnable {

    static final int META = 30;

    private final String nombre;
    private final List<String> llegadas;     // lista COMPARTIDA por todos los corredores
    private final Random azar = new Random();
    // volatile: el hilo narrador lee esta variable mientras el corredor la cambia
    private volatile int posicion = 0;

    public Corredor(String nombre, List<String> llegadas) {
        this.nombre = nombre;
        this.llegadas = llegadas;
    }

    @Override
    public void run() {
        try {
            while (posicion < META) {
                posicion = Math.min(META, posicion + azar.nextInt(4) + 1);   // avanza de 1 a 4
                Thread.sleep(50 + azar.nextInt(100));                          // descansa 50 a 150 ms
            }
            // Varios corredores pueden llegar casi a la vez: la lista se protege con synchronized
            synchronized (llegadas) {
                llegadas.add(nombre);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Dibuja la pista del corredor con caracteres simples, que se ven en cualquier consola. */
    public String pista() {
        return nombre + " |" + "=".repeat(posicion) + ">" + " ".repeat(META - posicion) + "| " + posicion;
    }

    public boolean llego() {
        return posicion >= META;
    }
}
