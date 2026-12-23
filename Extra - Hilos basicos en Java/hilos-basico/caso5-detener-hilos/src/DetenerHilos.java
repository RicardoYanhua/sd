/**
 * CASO 5 · Cómo DETENER un hilo correctamente (y los hilos daemon).
 *
 * Java NO permite "matar" un hilo desde afuera (Thread.stop() está prohibido
 * porque deja los datos a medias). Lo correcto es PEDIRLE que se detenga
 * y que el propio hilo termine su run():
 *
 *   a) Con una bandera "volatile boolean"
 *   b) Con interrupt(): despierta al hilo si está en sleep() / join() / wait()
 *
 * Uso: java -cp bin DetenerHilos
 */
public class DetenerHilos {

    // ===================== a) Bandera volatile =====================

    /**
     * volatile garantiza que cuando main cambie "activo" a false,
     * el otro hilo VEA el cambio. Sin volatile, el hilo podría
     * quedarse con una copia vieja del valor y no terminar nunca.
     */
    static class Reloj implements Runnable {
        private volatile boolean activo = true;

        public void detener() {
            activo = false;
        }

        @Override
        public void run() {
            int segundos = 0;
            while (activo) {
                System.out.println("   [Reloj] tic " + segundos++);
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    return;
                }
            }
            System.out.println("   [Reloj] vi activo=false, termino limpiamente");
        }
    }

    // ===================== b) interrupt() =====================

    static class Descarga implements Runnable {
        @Override
        public void run() {
            int porcentaje = 0;
            try {
                // isInterrupted(): ¿alguien me pidió que pare?
                while (!Thread.currentThread().isInterrupted() && porcentaje < 100) {
                    porcentaje += 10;
                    System.out.println("   [Descarga] " + porcentaje + "%");
                    Thread.sleep(300);   // si nos interrumpen aquí, salta InterruptedException
                }
            } catch (InterruptedException e) {
                System.out.println("   [Descarga] interrumpida en " + porcentaje + "%: limpio y salgo");
                // Al saltar la excepción, la marca de interrupción se borra.
                // Si el código de arriba necesitara saberlo, se vuelve a marcar:
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== a) Detener con bandera volatile ===");
        Reloj reloj = new Reloj();
        Thread hiloReloj = new Thread(reloj, "Reloj");
        hiloReloj.start();
        Thread.sleep(700);
        System.out.println("main: pido al reloj que se detenga");
        reloj.detener();
        hiloReloj.join();

        System.out.println("\n=== b) Detener con interrupt() ===");
        Thread hiloDescarga = new Thread(new Descarga(), "Descarga");
        hiloDescarga.start();
        Thread.sleep(1000);
        System.out.println("main: el usuario pulsó CANCELAR -> interrupt()");
        hiloDescarga.interrupt();
        hiloDescarga.join();

        System.out.println("\n=== c) Hilo daemon (de servicio) ===");
        // Un hilo daemon NO impide que el programa termine: cuando solo quedan
        // hilos daemon, la JVM se cierra. Sirve para tareas de fondo (ej. autoguardado).
        Thread autoguardado = new Thread(() -> {
            while (true) {
                System.out.println("   [Autoguardado] guardando...");
                try { Thread.sleep(250); } catch (InterruptedException e) { return; }
            }
        }, "Autoguardado");
        autoguardado.setDaemon(true);     // debe hacerse ANTES de start()
        autoguardado.start();

        Thread.sleep(600);
        System.out.println("main: termino. El daemon tenía un while(true), pero el programa se cierra igual.");
        // Prueba: comenta setDaemon(true) y verás que el programa nunca termina (detenlo con Ctrl+C).
    }
}
