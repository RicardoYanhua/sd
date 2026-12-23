/*
 CASO 07 - Hilos con extends Thread  (diapositiva 15)

 Nuestra clase SE CONVIERTE en un hilo.
   - run()   contiene la tarea
   - start() inicia el hilo
   - getName() se usa directamente porque la clase ya es un Thread
 */
package Nivel1_Basico;

// La clase hereda de Thread: el objeto ES el hilo.
class MiHilo extends Thread {

    private int repeticiones;

    // Constructor: recibe el nombre del hilo y cuántas veces contará.
    public MiHilo(String nombre, int repeticiones) {
        super(nombre);              // le pone nombre al hilo (si no, sería Thread-0, Thread-1...)
        this.repeticiones = repeticiones;
    }

    // La tarea del hilo: contar mostrando su nombre.
    @Override
    public void run() {
        for (int i = 1; i <= repeticiones; i++) {
            System.out.println(getName() + ": " + i);
            try {
                Thread.sleep(200);  // pausa para que se intercalen los hilos
            } catch (InterruptedException ex) {
                return;
            }
        }
        System.out.println(getName() + " terminó");
    }
}

public class Caso07_ExtendsThread {

    // Crea tres hilos con distinta cantidad de pasos y los inicia.
    public static void main(String[] args) {
        MiHilo h1 = new MiHilo("Hilo-Rojo", 3);
        MiHilo h2 = new MiHilo("Hilo-Azul", 5);
        MiHilo h3 = new MiHilo("Hilo-Verde", 4);

        // Se inician con start(); el orden de salida puede variar en cada ejecución.
        h1.start();
        h2.start();
        h3.start();
    }
}
