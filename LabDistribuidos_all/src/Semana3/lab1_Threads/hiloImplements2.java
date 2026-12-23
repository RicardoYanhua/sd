
package Semana3.lab1_Threads;

import java.util.logging.Level;
import java.util.logging.Logger;

public class hiloImplements2 implements Runnable {
    String id;

    // Constructor: guarda el identificador (ID) de la tarea.
    public hiloImplements2(String id) {
        this.id = id;
    }
    // Lo que hace el hilo: muestra su ID 11 veces, cada medio segundo.
    public void run(){
        for(int i = 0; i <= 10; i++){
            System.out.println("Proceso actual ID: "+this.id);
            try {
                Thread.sleep(500);
            } catch (InterruptedException ex) {
                Logger.getLogger(hiloImplements2.class.getName()).log(Level.SEVERE, null, ex);
            }
        }        
    }
    
    // Crea un Thread con esta tarea y lo inicia (así se puede llamar start() directamente).
    public void start(){
       Thread hilo = new Thread(this);
       hilo.start();
    }
    
    // Crea dos tareas y las inicia con su propio start().
    public static void main(String[] args) {
        
        hiloImplements2 h1 = new hiloImplements2("1");        
        hiloImplements2 h2 = new hiloImplements2("2");
                
        h1.start();
        h2.start();
        
    }        
}
