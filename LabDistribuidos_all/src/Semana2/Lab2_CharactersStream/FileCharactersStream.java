/*
FileOutputStream: escribir en el archivo
FileInputStream: leer del archivo

write(int): inserta valor entero caracter por caracter
white (String): Inserta todo el string

NOTA: despues de insercion fw.close para que funciones los metodos

MUEVE UNA IMAGEN DE UN LUGAR A OTRO
 */
package Semana2.Lab2_CharactersStream;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;

public class FileCharactersStream {

    FileReader fr = null;
    FileWriter fw = null;

    // Abre una ventana para elegir un archivo (tipo 1) o una carpeta (tipo 2) y lo devuelve.
    public static File selectFile(int tipo) {
        File file = null;
        JFileChooser selector = new JFileChooser();
        switch (tipo) {
            case 1:
                selector.setFileSelectionMode(JFileChooser.FILES_ONLY);
                break;
            case 2:
                selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                break;
        }
        int rpta = selector.showOpenDialog(selector);

        if (rpta == JFileChooser.APPROVE_OPTION) {
            file = selector.getSelectedFile();
            System.out.println("" + file.getPath());
        }
        return file;
    }

    // Lee el archivo elegido carácter por carácter y lo muestra.
    public void leerContenido() throws IOException {

        File file = selectFile(1);
        int intCar = 0;
        char caracter;
        try {
            fr = new FileReader(file);

        } catch (FileNotFoundException ex) {
            System.out.println("Error al abrir el archivo");
        }

        while (true) {
            try {
                intCar = fr.read();
            } catch (IOException ex) {
                System.out.println("Error capturar datos");
            }
            if (intCar != -1) {
                caracter = (char) intCar;
                System.out.print("" + caracter);
            } else {
                System.out.println("");
                break;
            }
        }
        fr.close();
    }

    // Agrega un texto al final del archivo elegido, carácter por carácter.
    public void escribirContenido(String texto) throws IOException {

        File file = selectFile(1);

        try {
            fw = new FileWriter(file, true);
        } catch (IOException ex) {
            System.out.println("Error al abrir archivo");
        }

        try {
            for (int i = 0; i < texto.length(); i++) {
                fw.write(texto.charAt(i));
            }
        } catch (IOException ex) {
            System.out.println("Error al escribir el contenido");
        }
        fw.close();
    }

    // Agrega un texto completo, de una sola vez, al final del archivo indicado.
    public void escribirContenido2(String texto, File file) {

        try {
            fw = new FileWriter(file, true);
            //for (int i =0;i<=texto.length();i++){

            fw.write(texto);
            System.out.println(texto);
            
            fw.close();
            //}

        } catch (IOException ex) {
            Logger.getLogger(FileCharactersStream.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    // Escribe un texto, lee el archivo y luego escribe en otro archivo.
    public static void main(String[] args) throws IOException {
        FileCharactersStream ob1 = new FileCharactersStream();
        ob1.escribirContenido("\nHola mi muñeca");
        ob1.leerContenido();

        ob1.escribirContenido2("\nSomos mas cada vez", new File("C:\\Ejem\\texto1.txt"));
    }
}
