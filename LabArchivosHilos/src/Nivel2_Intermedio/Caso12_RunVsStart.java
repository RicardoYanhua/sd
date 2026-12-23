/*
 CASO 12 - ¿Qué pasa si llamo a run() en lugar de start()?  (diapositiva 15)

 "Si llamamos a run directamente, no se crea un hilo nuevo."
   run()   -> el código se ejecuta en el MISMO hilo (main), uno detrás de otro
   start() -> se crea un hilo NUEVO y las tareas avanzan al mismo tiempo
 Además: un hilo solo se puede iniciar UNA vez.
 */
package Nivel2_Intermedio;

// Tarea que dice en qué hilo se está ejecutando.
class TareaQuienSoy implements Runnable {

    private String nombre;

    // Constructor: nombre de la tarea.
    public TareaQuienSoy(String nombre) {
        this.nombre = nombre;
    }

    // Muestra 3 pasos indicando qué hilo los ejecuta.
    @Override
    public void run() {
        for (int i = 1; i <= 3; i++) {
            System.out.println("  " + nombre + " paso " + i
                    + "  -> ejecutado por: " + Thread.currentThread().getName());
            try {
                Thread.sleep(150);
            } catch (InterruptedException ex) {
                return;
            }
        }
    }
}

public class Caso12_RunVsStart {

    // Ejecuta las mismas tareas primero con run() y luego con start(), midiendo el tiempo.
    public static void main(String[] args) throws InterruptedException {
        Thread a = new Thread(new TareaQuienSoy("Tarea A"), "Hilo-A");
        Thread b = new Thread(new TareaQuienSoy("Tarea B"), "Hilo-B");

        System.out.println("1) Llamando a run() directamente:");
        long t0 = System.currentTimeMillis();
        a.run();   // NO crea hilo: lo ejecuta main
        b.run();   // espera a que termine A
        System.out.println("   Tiempo: " + (System.currentTimeMillis() - t0) + " ms (una tras otra)\n");

        System.out.println("2) Llamando a start():");
        Thread c = new Thread(new TareaQuienSoy("Tarea A"), "Hilo-A");
        Thread d = new Thread(new TareaQuienSoy("Tarea B"), "Hilo-B");
        t0 = System.currentTimeMillis();
        c.start();   // crea un hilo nuevo
        d.start();
        // join() (extra): main espera a que el hilo termine, solo para medir el tiempo.
        c.join();
        d.join();
        System.out.println("   Tiempo: " + (System.currentTimeMillis() - t0) + " ms (al mismo tiempo)\n");

        System.out.println("3) Llamando a start() dos veces sobre el mismo hilo:");
        try {
            c.start();
        } catch (IllegalThreadStateException ex) {
            System.out.println("   Error: IllegalThreadStateException -> un hilo no se reinicia, se crea otro.");
        }
    }
}
