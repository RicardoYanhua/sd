/**
 * CASO 1 · Crear hilos con "extends Thread".
 *
 * Un HILO (thread) es una línea de ejecución dentro de un programa.
 * Todo programa empieza con un hilo llamado "main". Si creamos más hilos,
 * el programa puede hacer varias cosas "al mismo tiempo" (concurrencia).
 *
 * Observa en la salida:
 *   - Los mensajes de los hilos se MEZCLAN: se ejecutan a la vez.
 *   - El orden cambia cada vez que ejecutas: lo decide el sistema operativo.
 *   - "main" termina de crear los hilos y sigue, sin esperarlos.
 *
 * Uso: java -cp bin MainThread
 */
public class MainThread {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Inicio del programa en el hilo: " + Thread.currentThread().getName());

        // ---------- 1) start(): cada hilo corre en paralelo ----------
        System.out.println("\n=== Con start() ===");
        HiloSaludo h1 = new HiloSaludo("Hilo-A", 3);
        HiloSaludo h2 = new HiloSaludo("Hilo-B", 3);
        HiloSaludo h3 = new HiloSaludo("Hilo-C", 3);

        h1.start();     // start() crea un hilo NUEVO, que a su vez llama a run()
        h2.start();
        h3.start();
        System.out.println("main: ya lancé los 3 hilos y sigo trabajando...");

        // join() = esperar a que el hilo termine (se explica en el caso 3)
        h1.join();
        h2.join();
        h3.join();

        // ---------- 2) El error típico: llamar a run() en vez de start() ----------
        System.out.println("\n=== Con run() (ERROR común) ===");
        HiloSaludo x = new HiloSaludo("Hilo-X", 2);
        HiloSaludo y = new HiloSaludo("Hilo-Y", 2);
        x.run();        // NO crea un hilo: es una llamada normal a un método, se ejecuta en "main"
        y.run();        // por eso Y empieza recién cuando X terminó: todo es secuencial
        System.out.println("Con run() todo lo ejecutó \"main\", en orden, uno detrás de otro: no hubo concurrencia.");

        // ---------- 3) Un hilo no se puede iniciar dos veces ----------
        System.out.println("\n=== start() dos veces ===");
        try {
            h1.start();     // h1 ya terminó
        } catch (IllegalThreadStateException e) {
            System.out.println("IllegalThreadStateException: un hilo solo se puede iniciar UNA vez");
        }

        System.out.println("\nFin del programa");
    }
}
