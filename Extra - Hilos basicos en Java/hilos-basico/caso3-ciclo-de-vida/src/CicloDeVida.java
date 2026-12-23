/**
 * CASO 3 · Ciclo de vida de un hilo: estados, sleep(), join() e isAlive().
 *
 *            start()              termina run()
 *   NEW  ─────────────►  RUNNABLE ─────────────►  TERMINATED
 *                         │    ▲
 *          sleep(ms) /    │    │  pasa el tiempo /
 *          join(ms)       ▼    │  termina el otro hilo
 *                    TIMED_WAITING / WAITING / BLOCKED
 *
 *   NEW            creado, pero aún no se llamó a start()
 *   RUNNABLE       ejecutándose (o listo para ejecutarse)
 *   TIMED_WAITING  esperando un tiempo: sleep(500), join(1000)
 *   WAITING        esperando sin límite: join(), wait()
 *   BLOCKED        esperando entrar a un bloque synchronized (caso 6)
 *   TERMINATED     run() terminó
 *
 * Uso: java -cp bin CicloDeVida
 */
public class CicloDeVida {

    public static void main(String[] args) throws InterruptedException {

        Runnable trabajo = () -> {
            System.out.println("   [trabajador] empiezo a trabajar");
            long suma = 0;
            for (int i = 0; i < 50_000_000; i++) suma += i;     // trabajo de CPU -> RUNNABLE
            System.out.println("   [trabajador] cálculo listo, ahora duermo 500 ms");
            try {
                Thread.sleep(500);                                // -> TIMED_WAITING
            } catch (InterruptedException e) {
                return;
            }
            System.out.println("   [trabajador] terminé (suma=" + suma + ")");
        };

        Thread t = new Thread(trabajo, "Trabajador");

        // ---------- Estados ----------
        System.out.println("1) Antes de start():     " + t.getState() + "  isAlive=" + t.isAlive());

        t.start();
        System.out.println("2) Justo después:        " + t.getState() + "  isAlive=" + t.isAlive());

        Thread.sleep(250);     // main duerme un poco para que el trabajador llegue a su sleep
        System.out.println("3) Mientras duerme:      " + t.getState() + "  isAlive=" + t.isAlive());

        // ---------- join(): esperar a que termine ----------
        System.out.println("4) main espera con join()...");
        long t0 = System.currentTimeMillis();
        t.join();              // main se detiene aquí hasta que "Trabajador" termine
        System.out.println("   main esperó " + (System.currentTimeMillis() - t0) + " ms");
        System.out.println("5) Después de join():    " + t.getState() + "  isAlive=" + t.isAlive());

        // ---------- join(ms): esperar como máximo cierto tiempo ----------
        System.out.println("\n6) join con tiempo límite:");
        Thread lento = new Thread(() -> {
            try { Thread.sleep(2000); } catch (InterruptedException e) { /* fin */ }
        }, "Lento");
        lento.start();
        lento.join(300);       // espera 300 ms como máximo y sigue aunque no haya terminado
        System.out.println("   después de join(300): " + lento.getState() + "  isAlive=" + lento.isAlive()
                + "  -> main no esperó los 2 segundos completos");
        lento.join();

        // ---------- Información del hilo actual ----------
        Thread actual = Thread.currentThread();
        System.out.println("\n7) Hilo actual: nombre=" + actual.getName()
                + "  prioridad=" + actual.getPriority() + "  estado=" + actual.getState());
    }
}
