import java.util.ArrayList;
import java.util.List;

/**
 * CASO 8 · Ejemplo integrador: una carrera donde cada corredor es un hilo.
 *
 * Junta lo visto:
 *   - Runnable (Corredor) entregado a varios Thread
 *   - start() para que todos corran a la vez
 *   - un hilo "narrador" que dibuja la pista mientras los demás corren
 *   - synchronized para registrar el orden de llegada sin errores
 *   - join() para esperar a que todos lleguen
 *
 * Uso: java -cp bin CarreraDeHilos
 */
public class CarreraDeHilos {

    public static void main(String[] args) throws InterruptedException {
        List<String> llegadas = new ArrayList<>();
        String[] nombres = {"Rayo  ", "Trueno", "Viento", "Cometa"};

        List<Corredor> corredores = new ArrayList<>();
        List<Thread> hilos = new ArrayList<>();
        for (String n : nombres) {
            Corredor c = new Corredor(n, llegadas);
            corredores.add(c);
            hilos.add(new Thread(c, n.trim()));
        }

        // Hilo narrador: cada 300 ms muestra cómo va la carrera
        Thread narrador = new Thread(() -> {
            int vuelta = 0;
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("\n--- " + (vuelta++ * 300) + " ms ---");
                for (Corredor c : corredores) System.out.println(c.pista());
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "Narrador");
        narrador.setDaemon(true);

        System.out.println("¡En sus marcas... listos... YA!");
        for (Thread h : hilos) h.start();
        narrador.start();

        for (Thread h : hilos) h.join();     // esperar a que todos crucen la meta
        narrador.interrupt();
        narrador.join();

        System.out.println("\n--- Final ---");
        for (Corredor c : corredores) System.out.println(c.pista());

        System.out.println("\nORDEN DE LLEGADA");
        synchronized (llegadas) {
            for (int i = 0; i < llegadas.size(); i++) {
                System.out.println("  " + (i + 1) + "º " + llegadas.get(i).trim());
            }
        }
        System.out.println("\nEjecuta otra vez: el resultado cambia porque el planificador y el azar deciden.");
    }
}
