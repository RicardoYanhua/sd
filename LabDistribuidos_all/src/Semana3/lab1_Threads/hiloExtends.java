
package Semana3.lab1_Threads;

import java.util.logging.Level;
import java.util.logging.Logger;

public class hiloExtends extends Thread {
    String id;

    // Constructor: guarda el identificador (ID) del hilo.
    public hiloExtends(String id) {
        this.id = id;
    }
    // Lo que hace el hilo: muestra su ID 11 veces, cada medio segundo.
    public void run(){
        for(int i = 0; i <= 10; i++){
            System.out.println("Proceso actual ID: "+this.id);
            try {
                Thread.sleep(500);
            } catch (InterruptedException ex) {
                Logger.getLogger(hiloExtends.class.getName()).log(Level.SEVERE, null, ex);
            }
        }        
    }
    
    // Crea dos hilos y los inicia para que corran al mismo tiempo.
    public static void main(String[] args) {
        
        hiloExtends h1 = new hiloExtends("1");        
        hiloExtends h2 = new hiloExtends("2");
        
        h1.start();
        h2.start();
        
    }        
}
