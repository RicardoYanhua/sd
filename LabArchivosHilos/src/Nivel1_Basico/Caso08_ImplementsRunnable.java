/*
 CASO 08 - Hilos con implements Runnable  (diapositiva 16)

 Nuestra clase NO es un hilo, es una TAREA que se entrega a un Thread.
   - Creamos un Thread y le pasamos la tarea
   - También se inicia con start()
   - Para el nombre se usa Thread.currentThread().getName()
 */
package Nivel1_Basico;

// La tarea: lo que se debe hacer, sin ser un hilo.
class MiTarea implements Runnable {

    private String mensaje;

    // Constructor: el mensaje que mostrará la tarea en cada paso.
    public MiTarea(String mensaje) {
        this.mensaje = mensaje;
    }

    // Lo que hará el hilo que reciba esta tarea.
    @Override
    public void run() {
        // MiTarea no tiene getName(); se le pregunta al hilo que la está ejecutando.
        String hilo = Thread.currentThread().getName();
        for (int i = 1; i <= 3; i++) {
            System.out.println("[" + hilo + "] " + mensaje + " - paso " + i);
            try {
                Thread.sleep(250);
            } catch (InterruptedException ex) {
                return;
            }
        }
    }
}

public class Caso08_ImplementsRunnable {

    // Crea dos tareas, las entrega a dos Thread y los inicia.
    public static void main(String[] args) {
        MiTarea descargar = new MiTarea("Descargando archivo");
        MiTarea imprimir = new MiTarea("Imprimiendo reporte");

        Thread hilo1 = new Thread(descargar, "Hilo-1");   // Thread + tarea
        Thread hilo2 = new Thread(imprimir, "Hilo-2");

        hilo1.start();
        hilo2.start();

        // El main también es un hilo, con su propio nombre.
        System.out.println("Hilo principal: " + Thread.currentThread().getName());
    }
}
