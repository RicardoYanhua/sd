/*
 CASO 13 - Ventajas de Runnable frente a extends Thread  (diapositiva 17)

 Ventajas de implements Runnable que se prueban aquí:
   1) La clase todavía puede heredar de otra (aquí Saludo hereda de Persona)
   2) Una misma tarea puede usarse en varios hilos
 Con extends Thread ninguna de las dos es posible: Java no permite heredar de dos clases.
 */
package Nivel2_Intermedio;

// Clase "normal" de la que queremos heredar.
class Persona {

    protected String nombre;

    // Constructor: nombre de la persona.
    public Persona(String nombre) {
        this.nombre = nombre;
    }
}

// Hereda de Persona Y además es una tarea: esto no se podría con extends Thread.
class Saludo extends Persona implements Runnable {

    // Constructor: pasa el nombre a Persona.
    public Saludo(String nombre) {
        super(nombre);
    }

    // La misma tarea, ejecutada por varios hilos: cada uno se identifica con currentThread().
    @Override
    public void run() {
        String hilo = Thread.currentThread().getName();
        for (int i = 1; i <= 2; i++) {
            System.out.println(hilo + " dice: Hola, soy " + nombre + " (" + i + ")");
            try {
                Thread.sleep(200);
            } catch (InterruptedException ex) {
                return;
            }
        }
    }
}

public class Caso13_TareaCompartida {

    // Una sola tarea entregada a tres hilos distintos.
    public static void main(String[] args) {
        Saludo tarea = new Saludo("Ana");   // UN objeto tarea

        // TRES hilos que ejecutan la misma tarea.
        Thread h1 = new Thread(tarea, "Hilo-Lunes");
        Thread h2 = new Thread(tarea, "Hilo-Martes");
        Thread h3 = new Thread(tarea, "Hilo-Miércoles");

        h1.start();
        h2.start();
        h3.start();
    }
}
