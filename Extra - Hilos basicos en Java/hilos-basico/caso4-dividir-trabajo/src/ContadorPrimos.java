/**
 * Tarea que cuenta cuántos números PRIMOS hay en UNA PARTE del rango:
 * desde "inicio" (incluido) hasta "fin" (excluido).
 *
 * Como run() no puede devolver un valor (es void), el resultado se guarda
 * en un atributo y se lee DESPUÉS de hacer join() al hilo.
 */
public class ContadorPrimos implements Runnable {

    private final int inicio;
    private final int fin;
    private int cantidad;        // cada tarea tiene su propio resultado: no se comparte entre hilos

    public ContadorPrimos(int inicio, int fin) {
        this.inicio = inicio;
        this.fin = fin;
    }

    @Override
    public void run() {
        long t0 = System.currentTimeMillis();
        int c = 0;
        for (int n = inicio; n < fin; n++) {
            if (esPrimo(n)) c++;
        }
        cantidad = c;
        System.out.printf("   %s revisó [%,d .. %,d) -> %,d primos en %d ms%n",
                Thread.currentThread().getName(), inicio, fin, c, System.currentTimeMillis() - t0);
    }

    /** Solo es correcto llamarlo después de join(): ahí el hilo ya terminó. */
    public int getCantidad() {
        return cantidad;
    }

    /** Un número es primo si ningún número entre 2 y su raíz cuadrada lo divide. */
    static boolean esPrimo(int n) {
        if (n < 2) return false;
        for (int d = 2; (long) d * d <= n; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }
}
