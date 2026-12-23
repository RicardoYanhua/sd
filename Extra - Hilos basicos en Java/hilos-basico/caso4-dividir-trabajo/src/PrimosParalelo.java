/**
 * CASO 4 · Dividir un trabajo grande entre varios hilos.
 *
 * Problema: ¿cuántos números primos hay entre 1 y 5 000 000?
 *
 * Idea (la misma de los sistemas distribuidos, pero dentro de una sola PC):
 *   1) DIVIDIR el problema en partes        (cada hilo revisa un trozo del rango)
 *   2) Ejecutar las partes EN PARALELO      (start)
 *   3) ESPERAR a que todas terminen         (join)
 *   4) COMBINAR los resultados parciales    (sumar las cantidades)
 *
 * Para que valga la pena, cada parte debe tener MUCHO cálculo: crear un hilo tiene
 * un costo, y si el trabajo es muy pequeño, los hilos pueden ir incluso más lento.
 *
 * Uso: java -cp bin PrimosParalelo [cantidadDeHilos]
 */
public class PrimosParalelo {

    static final int LIMITE = 5_000_000;

    public static void main(String[] args) throws InterruptedException {
        int nucleos = Runtime.getRuntime().availableProcessors();
        int numHilos = args.length > 0 ? Integer.parseInt(args[0]) : nucleos;
        System.out.println("Tu PC tiene " + nucleos + " núcleos. Usaremos " + numHilos + " hilos.");

        // ---------- Versión secuencial: todo lo hace main ----------
        System.out.println("\nSecuencial (solo el hilo main):");
        long t0 = System.currentTimeMillis();
        ContadorPrimos todo = new ContadorPrimos(1, LIMITE + 1);
        todo.run();                                   // llamada normal: NO crea un hilo
        long msSecuencial = System.currentTimeMillis() - t0;

        // ---------- Versión con hilos ----------
        System.out.println("\nCon " + numHilos + " hilos:");
        t0 = System.currentTimeMillis();

        ContadorPrimos[] tareas = new ContadorPrimos[numHilos];
        Thread[] hilos = new Thread[numHilos];
        int tamanoParte = LIMITE / numHilos;

        // 1) y 2) Dividir y lanzar
        for (int i = 0; i < numHilos; i++) {
            int inicio = 1 + i * tamanoParte;
            // el último hilo se lleva también el resto de la división
            int fin = (i == numHilos - 1) ? LIMITE + 1 : inicio + tamanoParte;
            tareas[i] = new ContadorPrimos(inicio, fin);
            hilos[i] = new Thread(tareas[i], "Hilo-" + (i + 1));
            hilos[i].start();
        }

        // 3) Esperar a TODOS
        for (Thread h : hilos) h.join();

        // 4) Combinar
        int total = 0;
        for (ContadorPrimos t : tareas) total += t.getCantidad();
        long msHilos = System.currentTimeMillis() - t0;

        System.out.printf("%nSecuencial : %,d primos en %,d ms%n", todo.getCantidad(), msSecuencial);
        System.out.printf("Con hilos  : %,d primos en %,d ms%n", total, msHilos);
        System.out.printf("Aceleración: %.2f veces más rápido%n", (double) msSecuencial / Math.max(1, msHilos));
        System.out.println("¿Mismo resultado? " + (total == todo.getCantidad()));
        System.out.println("\nPrueba con 1, 2, 4 y 8 hilos: java -cp bin PrimosParalelo 8");
        System.out.println("Observa: los últimos tramos tardan más (números grandes = más divisiones),");
        System.out.println("y usar más hilos que núcleos ya no acelera: se turnan el mismo procesador.");
    }
}
