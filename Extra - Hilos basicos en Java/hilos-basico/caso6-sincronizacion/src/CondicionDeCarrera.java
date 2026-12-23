/**
 * CASO 6 · Condición de carrera y synchronized.
 *
 * 4 hilos depositan 1 sol, 100 000 veces cada uno, en la MISMA cuenta.
 * El saldo final debería ser 400 000.
 *
 *   - Sin synchronized: casi siempre sale MENOS (se pierden depósitos).
 *   - Con synchronized: siempre sale exacto.
 *
 * Es el mismo problema del caso 3 del rmi-lab (ContadorInseguro):
 * en un servidor, cada cliente es un hilo que toca los mismos datos.
 *
 * Uso: java -cp bin CondicionDeCarrera
 */
public class CondicionDeCarrera {

    static final int HILOS = 4;
    static final int DEPOSITOS = 100_000;

    public static void main(String[] args) throws InterruptedException {
        CuentaBancaria cuenta = new CuentaBancaria();
        int esperado = HILOS * DEPOSITOS;

        // ---------- 1) Sin sincronizar ----------
        ejecutar(HILOS, () -> {
            for (int i = 0; i < DEPOSITOS; i++) cuenta.depositarInseguro(1);
        });
        int inseguro = cuenta.getSaldo();
        System.out.printf("SIN synchronized: saldo = %,d   (esperado %,d, se perdieron %,d)%n",
                inseguro, esperado, esperado - inseguro);

        // ---------- 2) Con synchronized ----------
        cuenta.reiniciar();
        ejecutar(HILOS, () -> {
            for (int i = 0; i < DEPOSITOS; i++) cuenta.depositar(1);
        });
        System.out.printf("CON synchronized: saldo = %,d   (esperado %,d)%n", cuenta.getSaldo(), esperado);

        // ---------- 3) Bloque synchronized sobre un objeto ----------
        // También se puede sincronizar solo un PEDAZO de código, usando un objeto como "candado".
        int[] contador = {0};
        Object candado = new Object();
        ejecutar(HILOS, () -> {
            for (int i = 0; i < DEPOSITOS; i++) {
                synchronized (candado) {     // solo esta parte es exclusiva
                    contador[0]++;
                }
            }
        });
        System.out.printf("Bloque synchronized(candado): contador = %,d%n", contador[0]);

        // ---------- 4) Retiros concurrentes: nunca saldo negativo ----------
        System.out.println("\n5 personas intentan retirar 30 de una cuenta con 100 al mismo tiempo:");
        cuenta.reiniciar();
        cuenta.depositar(100);
        Thread[] personas = new Thread[5];
        for (int i = 0; i < personas.length; i++) {
            personas[i] = new Thread(() -> {
                boolean ok = cuenta.retirar(30);
                System.out.println("   " + Thread.currentThread().getName() + (ok ? " retiró 30" : " -> saldo insuficiente"));
            }, "Persona-" + (i + 1));
            personas[i].start();
        }
        for (Thread p : personas) p.join();
        System.out.println("   Saldo final: " + cuenta.getSaldo() + " (solo 3 pudieron retirar)");
    }

    /** Lanza n hilos con la misma tarea y espera a que todos terminen. */
    static void ejecutar(int n, Runnable tarea) throws InterruptedException {
        Thread[] hilos = new Thread[n];
        for (int i = 0; i < n; i++) {
            hilos[i] = new Thread(tarea, "Hilo-" + (i + 1));
            hilos[i].start();
        }
        for (Thread h : hilos) h.join();
    }
}
