/** El consumidor HEREDA de Thread, para ver las dos formas trabajando juntas. */
public class Consumidor extends Thread {

    private final Buffer buffer;
    private final int pausaMs;

    public Consumidor(String nombre, Buffer buffer, int pausaMs) {
        super(nombre);
        this.buffer = buffer;
        this.pausaMs = pausaMs;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String item = buffer.sacar();
                if (item.equals("FIN")) break;
                Thread.sleep(pausaMs);           // tiempo que tarda en procesar cada pedido
            }
            System.out.println(getName() + " terminó");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
