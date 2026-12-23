/*
FileOutputStream: escribir en el archivo
FileInputStream: leer del archivo

LEE EL CONTENIDO DE UN ARCHIVO DE TEXTO Y ESCRIBE EN SU CONTENIDO, 
CONVIRTIENDO LOS DATOS INT A STRING
 */
package Semana2.Lab1_ByteStream;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class FileBytesStream_ReadBytes {

    // Abre una ventana para elegir un archivo y lo devuelve.
    public static File selectFile() {
        File file = null;
        JFileChooser selector = new JFileChooser();
        selector.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int rpta = selector.showOpenDialog(selector);

        if (rpta == JFileChooser.APPROVE_OPTION) {
            file = selector.getSelectedFile();
            System.out.println("" + file.getPath());
        }
        return file;
    }

    // Lee el archivo byte por byte y muestra su texto en la consola.
    public static void FileReadData() {
        File file = selectFile();
        if (file != null) {
            try {
                FileInputStream fis = new FileInputStream(file);
                int data = 0;

                while (true) {
                    try {
                        data = fis.read();

                        if (data != -1) {
                            System.out.print("" + (char) data);
                        } else {
                            System.out.println("");
                            break;
                        }
                    } catch (IOException ex) {
                        System.out.println("Error al obtener dato");
                    }
                }
                try {
                    fis.close();
                } catch (IOException ex) {
                    Logger.getLogger(FileBytesStream_ReadBytes.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (FileNotFoundException ex) {
                System.out.println("Error en el archivo");
            }
        } else {
            System.out.println("Ningun archivo seleccionado");
        }
    }

    // Pide un texto y lo agrega al final del archivo elegido, byte por byte.
    public static void FileWriteData() {
        String input = "";
        int data;
        File file = selectFile();
        if (file != null) {
            try {
                FileOutputStream fos = new FileOutputStream(file, true);
                input = JOptionPane.showInputDialog("Ingrese una cadena: ");
                for (int i = 0; i < input.length(); i++) {
                    data = (int) input.charAt(i);
                    try {
                        fos.write(data);
                    } catch (IOException ex) {
                        System.out.println("Error al escribir en archivo");
                    }
                }
                try {
                    fos.close();
                } catch (IOException ex) {
                    Logger.getLogger(FileBytesStream_ReadBytes.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (FileNotFoundException ex) {
                System.out.println("Error en el archivo");
            }
        }
    }

    // Ejecuta la lectura del archivo.
    public static void main(String[] args) {

        // FileWriteData();
        FileReadData();
    }
}
