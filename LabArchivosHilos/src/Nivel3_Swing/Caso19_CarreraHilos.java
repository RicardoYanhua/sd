/*
 CASO 19 - Carrera de hilos (versión visual del Ejercicio 3)

 Tres tareas Runnable corren al mismo tiempo, cada una a su propia velocidad (sleep al azar):
   Números: 1..5    Letras: A..E    Vocales: a, e, i, o, u
 - Cada paso se ve en su barra y en el registro de eventos.
 - Un cuarto hilo, el "Árbitro", espera a los tres con join() y guarda el resultado
   en carrera.txt con FileWriter (modo agregar = historial).
 - "Ver historial" lee carrera.txt con BufferedReader + UTF-8.
 */
package Nivel3_Swing;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Caso19_CarreraHilos extends JFrame {

    private static final String ARCHIVO = "carrera.txt";
    private static final String[] NOMBRES = {"Números", "Letras", "Vocales"};
    private static final String[][] PASOS = {
        {"1", "2", "3", "4", "5"},
        {"A", "B", "C", "D", "E"},
        {"a", "e", "i", "o", "u"}
    };

    private JProgressBar[] barras = new JProgressBar[3];
    private JLabel[] valores = new JLabel[3];
    private JTextArea registro = new JTextArea();
    private JButton bIniciar = new JButton("Iniciar carrera");
    private JButton bHistorial = new JButton("Ver historial");
    private JButton bBorrar = new JButton("Borrar historial");

    // Orden de llegada: solo se modifica dentro del hilo de Swing (invokeLater), así no se mezcla.
    private ArrayList<String> llegada = new ArrayList<>();
    private Random azar = new Random();

    // Constructor: arma la ventana.
    public Caso19_CarreraHilos() {
        super("Caso 19 - Carrera de hilos");
        construirInterfaz();
        setSize(620, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    // Una fila por corredor (nombre, barra, valor actual), registro al centro y botones abajo.
    private void construirInterfaz() {
        JPanel pista = new JPanel(new GridLayout(3, 1, 6, 6));
        pista.setBorder(BorderFactory.createTitledBorder("Pista"));
        for (int i = 0; i < 3; i++) {
            barras[i] = new JProgressBar(0, 5);
            barras[i].setStringPainted(true);
            valores[i] = new JLabel("-", JLabel.CENTER);
            valores[i].setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
            valores[i].setPreferredSize(new Dimension(50, 30));
            JLabel nombre = new JLabel(NOMBRES[i]);
            nombre.setPreferredSize(new Dimension(80, 30));

            JPanel fila = new JPanel(new BorderLayout(8, 0));
            fila.add(nombre, BorderLayout.WEST);
            fila.add(barras[i], BorderLayout.CENTER);
            fila.add(valores[i], BorderLayout.EAST);
            pista.add(fila);
        }

        registro.setEditable(false);
        registro.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(registro);
        sp.setBorder(BorderFactory.createTitledBorder("Registro de eventos (orden real de ejecución)"));

        JPanel botones = new JPanel();
        botones.add(bIniciar);
        botones.add(bHistorial);
        botones.add(bBorrar);

        add(pista, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        bIniciar.addActionListener(e -> iniciarCarrera());
        bHistorial.addActionListener(e -> verHistorial());
        bBorrar.addActionListener(e -> borrarHistorial());
    }

    // ===================== La tarea de cada corredor =====================
    private class Corredor implements Runnable {

        private int indice;   // 0 = Números, 1 = Letras, 2 = Vocales

        // Constructor: qué corredor es.
        Corredor(int indice) {
            this.indice = indice;
        }

        // Recorre sus 5 pasos durmiendo un tiempo al azar entre cada uno.
        @Override
        public void run() {
            for (int p = 0; p < 5; p++) {
                try {
                    Thread.sleep(200 + azar.nextInt(700));   // velocidad distinta en cada carrera
                } catch (InterruptedException ex) {
                    return;
                }
                final int paso = p;
                final String hilo = Thread.currentThread().getName();
                // La ventana solo se toca desde el hilo de Swing.
                SwingUtilities.invokeLater(() -> {
                    barras[indice].setValue(paso + 1);
                    barras[indice].setString((paso + 1) + " / 5");
                    valores[indice].setText(PASOS[indice][paso]);
                    registro.append(String.format("%-8s -> %s%n", hilo, PASOS[indice][paso]));
                    if (paso == 4) {
                        llegada.add(hilo);   // llegó a la meta
                        registro.append("   *** " + hilo + " llegó en el puesto " + llegada.size() + " ***\n");
                    }
                });
            }
        }
    }

    // ===================== El árbitro: espera a todos y guarda el resultado =====================
    private class Arbitro implements Runnable {

        private Thread[] corredores;

        // Constructor: los hilos que debe esperar.
        Arbitro(Thread[] corredores) {
            this.corredores = corredores;
        }

        // join() bloquea al árbitro (no a la ventana) hasta que cada corredor termina.
        @Override
        public void run() {
            try {
                for (Thread t : corredores) {
                    t.join();
                }
            } catch (InterruptedException ex) {
                return;
            }
            // Se pasa al hilo de Swing para leer "llegada" y el registro de forma segura.
            SwingUtilities.invokeLater(() -> {
                guardarResultado();
                registro.append("\nGanador: " + llegada.get(0) + ". Resultado guardado en " + ARCHIVO + "\n");
                bIniciar.setEnabled(true);
            });
        }
    }

    // Reinicia la pista y lanza los 3 corredores y el árbitro.
    private void iniciarCarrera() {
        llegada.clear();
        registro.setText("¡Salida!\n");
        bIniciar.setEnabled(false);
        Thread[] hilos = new Thread[3];
        for (int i = 0; i < 3; i++) {
            barras[i].setValue(0);
            barras[i].setString("0 / 5");
            valores[i].setText("-");
            hilos[i] = new Thread(new Corredor(i), NOMBRES[i]);   // tarea + nombre del hilo
        }
        for (Thread h : hilos) {
            h.start();
        }
        new Thread(new Arbitro(hilos), "Árbitro").start();
    }

    // Agrega al final de carrera.txt la fecha, el orden de llegada y todos los eventos.
    private void guardarResultado() {
        try {
            FileWriter fw = new FileWriter(ARCHIVO, true);   // true: se acumula un historial
            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            fw.write("===== Carrera del " + fecha + " =====\n");
            for (int i = 0; i < llegada.size(); i++) {
                fw.write((i + 1) + "º lugar: " + llegada.get(i) + "\n");
            }
            fw.write("Eventos:\n" + registro.getText() + "\n");
            fw.close();
        } catch (IOException ex) {
            registro.append("No se pudo guardar: " + ex.getMessage() + "\n");
        }
    }

    // Lee carrera.txt línea por línea y solo muestra los resúmenes (fecha y puestos).
    private void verHistorial() {
        File f = new File(ARCHIVO);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "Aún no hay carreras guardadas.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        int carreras = 0;
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(new FileInputStream(f), "utf-8"));
            String linea;
            while ((linea = in.readLine()) != null) {
                if (linea.startsWith("=====")) {
                    carreras++;
                    sb.append("\n").append(linea).append("\n");
                } else if (linea.contains("º lugar")) {
                    sb.append("   ").append(linea).append("\n");
                }
            }
            in.close();
        } catch (IOException ex) {
            sb.append("Error: ").append(ex.getMessage());
        }
        JTextArea t = new JTextArea("Carreras registradas: " + carreras + "\n" + sb);
        t.setEditable(false);
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(420, 300));
        JOptionPane.showMessageDialog(this, sp, "Historial (" + ARCHIVO + ")", JOptionPane.PLAIN_MESSAGE);
    }

    // Vacía el historial (FileWriter sin true reemplaza el contenido).
    private void borrarHistorial() {
        try {
            new FileWriter(ARCHIVO).close();
            registro.setText("Historial borrado.\n");
        } catch (IOException ex) {
            registro.append("Error: " + ex.getMessage() + "\n");
        }
    }

    // Aplica el tema y abre la ventana.
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new Caso19_CarreraHilos().setVisible(true));
    }
}
