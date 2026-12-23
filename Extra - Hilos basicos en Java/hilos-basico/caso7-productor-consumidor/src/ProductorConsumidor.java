/**
 * CASO 7 · Productor–Consumidor con wait() / notifyAll().
 *
 * Problema clásico de concurrencia (y de sistemas distribuidos: colas de mensajes,
 * servidores que reciben peticiones más rápido de lo que las procesan, etc.).
 *
 *   Productor ──► [ buffer de 3 ] ──► Consumidor
 *   (cocinero)       (bandeja)          (mesero)
 *
 * Experimento 1: el productor es más RÁPIDO -> el buffer se llena y el productor espera.
 * Experimento 2: el consumidor es más RÁPIDO -> el buffer se vacía y el consumidor espera.
 *
 * Uso: java -cp bin ProductorConsumidor
 */
public class ProductorConsumidor {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Experimento 1: productor rápido (50 ms), consumidor lento (300 ms) ===");
        experimento(50, 300);

        System.out.println("\n=== Experimento 2: productor lento (300 ms), consumidor rápido (50 ms) ===");
        experimento(300, 50);
    }

    static void experimento(int pausaProductor, int pausaConsumidor) throws InterruptedException {
        Buffer buffer = new Buffer(3);

        Thread productor = new Thread(new Productor(buffer, 6, pausaProductor), "Cocinero");  // Runnable
        Consumidor consumidor = new Consumidor("Mesero", buffer, pausaConsumidor);               // Thread

        productor.start();
        consumidor.start();

        productor.join();
        consumidor.join();
    }
}
