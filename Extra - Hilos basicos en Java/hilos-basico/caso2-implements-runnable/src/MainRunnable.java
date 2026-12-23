/**
 * CASO 2 · Crear hilos con "implements Runnable".
 *
 * Tres formas de escribir un Runnable:
 *   a) Una clase que implementa Runnable        (TareaContar, Cajero)
 *   b) Una clase anónima                         (new Runnable() { ... })
 *   c) Una expresión lambda (Java 8+)            (() -> { ... })
 *
 * extends Thread         vs   implements Runnable
 * ------------------------------------------------------------
 * La clase ES un hilo         La clase es un TRABAJO para un hilo
 * Ya no puede heredar de      Puede heredar de otra clase
 *   otra clase
 * Mezcla tarea e hilo         Separa la tarea del hilo (mejor diseño)
 * Se usa: new MiHilo().start()  Se usa: new Thread(tarea).start()
 *
 * Uso: java -cp bin MainRunnable
 */
public class MainRunnable {

    public static void main(String[] args) throws InterruptedException {

        // ---------- a) Clase que implementa Runnable ----------
        System.out.println("=== a) Clase que implementa Runnable ===");
        TareaContar tarea = new TareaContar(3);
        Thread t1 = new Thread(tarea, "Contador-1");    // new Thread(tarea, nombreDelHilo)
        Thread t2 = new Thread(tarea, "Contador-2");    // la MISMA tarea puede darse a varios hilos
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // ---------- b) Clase anónima ----------
        System.out.println("\n=== b) Clase anónima ===");
        Thread t3 = new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.println("Hola desde una clase anónima, hilo: " + Thread.currentThread().getName());
            }
        }, "Anonimo");
        t3.start();
        t3.join();

        // ---------- c) Lambda: la forma más corta ----------
        System.out.println("\n=== c) Lambda ===");
        Runnable saludo = () -> System.out.println("Hola desde una lambda, hilo: " + Thread.currentThread().getName());
        Thread t4 = new Thread(saludo, "Lambda");
        t4.start();
        t4.join();

        // ---------- d) Por qué Runnable: la clase ya hereda de otra ----------
        System.out.println("\n=== d) Cajeros (heredan de Empleado e implementan Runnable) ===");
        Thread caja1 = new Thread(new Cajero("Ana", 3));
        Thread caja2 = new Thread(new Cajero("Luis", 2));
        caja1.start();
        caja2.start();
        caja1.join();
        caja2.join();

        System.out.println("\nTodos los hilos terminaron.");
    }
}
