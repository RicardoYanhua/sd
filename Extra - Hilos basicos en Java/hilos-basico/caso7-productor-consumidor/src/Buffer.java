import java.util.LinkedList;
import java.util.Queue;

/**
 * Buffer compartido de capacidad limitada (como una bandeja con espacio para 3 platos).
 *
 * Dos reglas:
 *   - Si está LLENO, el productor debe ESPERAR a que alguien saque algo.
 *   - Si está VACÍO, el consumidor debe ESPERAR a que alguien ponga algo.
 *
 * wait()      -> el hilo suelta el candado (synchronized) y se duerme hasta que lo avisen
 * notifyAll() -> despierta a todos los hilos que hicieron wait() sobre este objeto
 *
 * Ambos SOLO se pueden usar dentro de un método o bloque synchronized.
 */
public class Buffer {

    private final Queue<String> cola = new LinkedList<>();
    private final int capacidad;

    public Buffer(int capacidad) {
        this.capacidad = capacidad;
    }

    public synchronized void poner(String item) throws InterruptedException {
        // Se usa while (no if): al despertar hay que volver a comprobar la condición,
        // porque otro hilo pudo haber llenado el buffer antes.
        while (cola.size() == capacidad) {
            System.out.println("      (buffer LLENO, " + Thread.currentThread().getName() + " espera)");
            wait();
        }
        cola.add(item);
        System.out.println(Thread.currentThread().getName() + " puso   " + item + "   buffer=" + cola);
        notifyAll();     // avisar a los consumidores que ya hay algo
    }

    public synchronized String sacar() throws InterruptedException {
        while (cola.isEmpty()) {
            System.out.println("      (buffer VACÍO, " + Thread.currentThread().getName() + " espera)");
            wait();
        }
        String item = cola.poll();
        System.out.println(Thread.currentThread().getName() + " sacó   " + item + "   buffer=" + cola);
        notifyAll();     // avisar a los productores que ya hay espacio
        return item;
    }
}
