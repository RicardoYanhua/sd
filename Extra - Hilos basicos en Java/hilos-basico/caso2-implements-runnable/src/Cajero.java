/**
 * ¿Por qué se prefiere Runnable?
 *
 * Java NO permite herencia múltiple: Cajero ya hereda de Empleado,
 * así que NO podría hacer "extends Thread". Pero SÍ puede implementar Runnable.
 */
public class Cajero extends Empleado implements Runnable {

    private final int clientes;

    public Cajero(String nombre, int clientes) {
        super(nombre);
        this.clientes = clientes;
    }

    @Override
    public void run() {
        for (int i = 1; i <= clientes; i++) {
            System.out.println("Cajero " + nombre + " atiende al cliente " + i);
            try {
                Thread.sleep(120);
            } catch (InterruptedException e) {
                return;
            }
        }
        System.out.println("Cajero " + nombre + " cerró su caja");
    }
}
