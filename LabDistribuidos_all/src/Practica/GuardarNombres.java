package Practica;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class GuardarNombres extends JPanel{

    GuardarNombres() {

        setLayout(null);
        setLocation(0, 0);
        setSize(400, 300);
        setBackground(java.awt.Color.white);


        JTextField nombreField = new JTextField(20);
        
        nombreField.setLocation(50, 50);
        nombreField.setBounds(50, 50, 200, 30);
        nombreField.setSize(200, 30);
        nombreField.setText("Ingrese un nombre");
        add(nombreField);



        JTextArea nombresArea = new JTextArea();
        nombresArea.setBounds(50, 150, 300, 100);
        nombresArea.setEditable(false);
        nombresArea.setText("Nombres guardados:\n");

        add(nombresArea);




        JButton guardarButton = new JButton("Guardar");
        guardarButton.setBounds(50, 100, 100, 30);
        guardarButton.addActionListener(e -> {
            String nombre = nombreField.getText();
            nombresArea.append(nombre + "\n");
            nombreField.setText("");

        });
        add(guardarButton);


        JButton salirButton = new JButton("Salir");
        salirButton.setBounds(200, 100, 100, 30);
        salirButton.addActionListener(e -> {
            this.guardarNombresEnArchivo(nombresArea.getText().split("\n"), "nombres.txt");
        });
        add(salirButton);
    

    }


    public static void main(String[] args) {

        JFrame form = new JFrame("Guardar Nombres");
        form.setSize(400, 300);
        form.setVisible(true);
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        form.setLocationRelativeTo(null);
        
        form.add(new GuardarNombres());

    }

    public void guardarNombresEnArchivo(String[] nombres, String nombreArchivo) {
        File archivo = new File(nombreArchivo);
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo))) {
            for (String nombre : nombres) {
                escritor.write(nombre);
                escritor.newLine();
            }
            System.out.println("Nombres guardados en el archivo " + nombreArchivo);
        } catch (IOException e) {
            System.out.println("Error al guardar los nombres: " + e.getMessage());
        }
    }

}
