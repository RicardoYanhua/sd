/*
PARA PODER LEER LA Ñ
se debe usa el bufferereader y el inputstreamreader
 */
package Semana2.Lab1_ByteStream;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class FileBytesStream_ReadText2 {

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

    // Lee el archivo carácter por carácter en UTF-8 (así se leen bien la ñ y las tildes).
    public static void FileReadData() {
        File file = selectFile();
        if (file != null) {
            try {
                FileInputStream fis = new FileInputStream(file);
                BufferedReader in = new BufferedReader(new InputStreamReader(fis, "utf-8"));
                int data = 0;

                while (true) {
                    try {
                        data = in.read();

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
                    Logger.getLogger(FileBytesStream_ReadText2.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (FileNotFoundException ex) {
                System.out.println("Error en el archivo");
            } catch (UnsupportedEncodingException ex) {
                Logger.getLogger(FileBytesStream_ReadText2.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            System.out.println("Ningun archivo seleccionado");
        }
    }
    
    // Lee el archivo línea por línea en UTF-8 y lo muestra.
    public static void FileReadData_ReadLine() {
        File file = selectFile();
        if (file != null) {
            try {
                FileInputStream fis = new FileInputStream(file);
                BufferedReader in = new BufferedReader(new InputStreamReader(fis, "utf-8"));
                
                String data = "";

                while (true) {
                    try {
                        data = in.readLine();

                        if (data != null) {
                            System.out.println(data);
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
                    Logger.getLogger(FileBytesStream_ReadText2.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (FileNotFoundException ex) {
                System.out.println("Error en el archivo");
            } catch (UnsupportedEncodingException ex) {
                Logger.getLogger(FileBytesStream_ReadText2.class.getName()).log(Level.SEVERE, null, ex);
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
                    Logger.getLogger(FileBytesStream_ReadText2.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (FileNotFoundException ex) {
                System.out.println("Error en el archivo");
            }
        }
    }

    // Ejecuta la lectura línea por línea.
    public static void main(String[] args) {

        // FileWriteData();
        //FileReadData();
        FileReadData_ReadLine();
    }
}
