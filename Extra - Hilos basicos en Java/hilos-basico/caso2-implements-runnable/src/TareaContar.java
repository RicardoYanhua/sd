/**
 * Una TAREA que implementa Runnable.
 *
 * Runnable es una interfaz con un solo método: void run().
 * La clase NO es un hilo: es el TRABAJO que un hilo va a ejecutar.
 * Para ejecutarla se le entrega a un Thread:  new Thread(tarea).start();
 */
public class TareaContar implements Runnable {

    private final int hasta;

    public TareaContar(int hasta) {
        this.hasta = hasta;
    }

    @Override
    public void run() {
        // Aquí no podemos usar getName() (no heredamos de Thread),
        // pero sí preguntar qué hilo está ejecutando esta tarea:
        String hilo = Thread.currentThread().getName();
        for (int i = 1; i <= hasta; i++) {
            System.out.println(hilo + " cuenta " + i);
            try {
                Thread.sleep(80);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
