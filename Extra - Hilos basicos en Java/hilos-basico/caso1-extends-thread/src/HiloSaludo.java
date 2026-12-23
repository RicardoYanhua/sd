/**
 * Un hilo creado HEREDANDO de Thread.
 *
 * Pasos:
 *   1) extends Thread
 *   2) Sobrescribir run(): ahí va el código que ejecutará el hilo
 *   3) Crear el objeto y llamar a start() (¡no a run()!)
 */
public class HiloSaludo extends Thread {

    private final int repeticiones;

    public HiloSaludo(String nombre, int repeticiones) {
        super(nombre);                 // el constructor de Thread recibe el nombre del hilo
        this.repeticiones = repeticiones;
    }

    /** Lo que hace el hilo. Cuando run() termina, el hilo muere. */
    @Override
    public void run() {
        for (int i = 1; i <= repeticiones; i++) {
            // getName() es un método heredado de Thread: el nombre de ESTE objeto hilo.
            // Thread.currentThread() dice qué hilo está ejecutando realmente el código.
            System.out.println(getName() + " -> saludo " + i
                    + "   (lo ejecuta el hilo: " + Thread.currentThread().getName() + ")");
            try {
                Thread.sleep(100);     // pausa de 100 ms: deja que otros hilos avancen
            } catch (InterruptedException e) {
                // sleep obliga a capturar esta excepción (ver caso 5)
                return;
            }
        }
        System.out.println(getName() + " terminó");
    }
}
