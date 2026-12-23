/*
 CASO 14 - Hilos que escriben archivos al mismo tiempo

 Mezcla los dos temas:
   - Dos tareas Runnable trabajan a la vez: una guarda los números pares y otra los impares,
     cada una en SU PROPIO archivo con FileWriter.
   - El hilo main espera con join() (extra) a que ambas terminen.
   - Luego main lee los dos archivos con BufferedReader y junta los resultados.
 */
package Nivel2_Intermedio;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

// Tarea que escribe en un archivo los números desde "inicio" hasta "fin" saltando de 2 en 2.
class TareaEscribirNumeros implements Runnable {

    private String archivo;
    private int inicio, fin;

    // Constructor: archivo de salida y rango de números.
    public TareaEscribirNumeros(String archivo, int inicio, int fin) {
        this.archivo = archivo;
        this.inicio = inicio;
        this.fin = fin;
    }

    // Cada hilo abre, escribe y cierra SU archivo: no comparten nada, así no se mezclan.
    @Override
    public void run() {
        String hilo = Thread.currentThread().getName();
        try {
            FileWriter fw = new FileWriter(archivo);
            for (int i = inicio; i <= fin; i += 2) {
                fw.write(i + "\n");
                System.out.println(hilo + " escribió " + i + " en " + archivo);
                Thread.sleep(100);   // simula un trabajo lento
            }
            fw.close();
        } catch (IOException | InterruptedException ex) {
            System.out.println(hilo + " falló: " + ex.getMessage());
        }
    }
}

public class Caso14_HilosYArchivos {

    // Lee un archivo de números y devuelve su suma.
    public static int sumarArchivo(String ruta) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), "utf-8"));
        int suma = 0;
        String linea;
        while ((linea = in.readLine()) != null) {
            suma += Integer.parseInt(linea);
        }
        in.close();
        return suma;
    }

    // Lanza los dos hilos, espera que terminen y combina los resultados.
    public static void main(String[] args) throws Exception {
        Thread pares = new Thread(new TareaEscribirNumeros("pares.txt", 2, 10), "Hilo-Pares");
        Thread impares = new Thread(new TareaEscribirNumeros("impares.txt", 1, 9), "Hilo-Impares");

        pares.start();
        impares.start();

        // Sin join(), main leería los archivos ANTES de que los hilos terminen de escribirlos.
        pares.join();
        impares.join();

        int sp = sumarArchivo("pares.txt");
        int si = sumarArchivo("impares.txt");
        System.out.println("\nSuma de pares.txt:   " + sp);
        System.out.println("Suma de impares.txt: " + si);
        System.out.println("Total (1 al 10):     " + (sp + si));
    }
}
