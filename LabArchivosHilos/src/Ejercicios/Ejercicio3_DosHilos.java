/*
 EJERCICIO 3 - Dos hilos
 Crea dos hilos con Runnable: uno cuenta del 1 al 5 y el otro muestra las letras de la A a la E.

 Cada clase es una TAREA (implements Runnable), no un hilo.
 El hilo se crea aparte con new Thread(tarea) y se inicia con start().
 */
package Ejercicios;



// Tarea 1: cuenta del 1 al 5.
class TareaContar implements Runnable {

    // Lo que hará el hilo. Thread.currentThread() nos da el hilo que ejecuta esta tarea.
    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println(Thread.currentThread().getName() + ": " + i);
            pausa(300);
        }
    }

    // Duerme el hilo unos milisegundos para que se note que los dos avanzan "a la vez".
    private void pausa(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ex) {
            System.out.println("Hilo interrumpido");
        }
    }
}

// Tarea 2: muestra las letras de la A a la E.
class TareaLetras implements Runnable {

    // Recorre los caracteres de 'A' a 'E' (un char también se puede incrementar).
    @Override
    public void run() {
        for (char letra = 'A'; letra <= 'E'; letra++) {
            System.out.println(Thread.currentThread().getName() + ": " + letra);
            try {
                Thread.sleep(300);
            } catch (InterruptedException ex) {
                System.out.println("Hilo interrumpido");
            }
        }
    }
}

public class Ejercicio3_DosHilos {

    // Crea las dos tareas, se las entrega a dos Thread y los inicia.
    public static void main(String[] args) {
        TareaContar contar = new TareaContar();
        TareaLetras letras = new TareaLetras();

        // El segundo parámetro es el nombre del hilo (se ve en getName()).
        Thread hilo1 = new Thread(contar, "Números");
        Thread hilo2 = new Thread(letras, "Letras");

        // start() crea el hilo nuevo y llama a run() dentro de él.
        hilo1.start();
        hilo2.start();

        System.out.println("main ya terminó, pero los hilos siguen trabajando...");
        // Resultado: números y letras salen intercalados; el orden puede variar.
    }
}
