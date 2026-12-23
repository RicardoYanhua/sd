/** El productor IMPLEMENTA Runnable: es una tarea que se le entrega a un Thread. */
public class Productor implements Runnable {

    private final Buffer buffer;
    private final int cantidad;
    private final int pausaMs;

    public Productor(Buffer buffer, int cantidad, int pausaMs) {
        this.buffer = buffer;
        this.cantidad = cantidad;
        this.pausaMs = pausaMs;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= cantidad; i++) {
                buffer.poner("pedido-" + i);
                Thread.sleep(pausaMs);           // tiempo que tarda en preparar el siguiente
            }
            buffer.poner("FIN");                 // señal para que el consumidor sepa que no hay más
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
