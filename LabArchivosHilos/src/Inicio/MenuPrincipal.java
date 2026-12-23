/*
 MENÚ PRINCIPAL - Lanza todos los ejercicios y casos del proyecto.

 - Los casos de consola se ejecutan en un hilo aparte, y su System.out se muestra
   en el panel "Consola" de esta ventana (y también en la consola de NetBeans).
 - Los casos Swing abren su propia ventana.
 Cada caso también se puede ejecutar solo: clic derecho sobre el archivo > Run File (Shift+F6).
 */
package Inicio;

import Ejercicios.*;
import Nivel1_Basico.*;
import Nivel2_Intermedio.*;
import Nivel3_Swing.*;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class MenuPrincipal extends JFrame {

    // Lo que hace un botón: ejecutar el main de un caso.
    interface Accion {
        void ejecutar() throws Exception;
    }

    private JTextArea consola = new JTextArea();
    private static final String[] SIN_ARGS = new String[0];

    // Constructor: arma las pestañas por nivel y el panel de consola.
    public MenuPrincipal() {
        super("Archivos e hilos en Java - Casos prácticos");
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Ejercicios de clase", panelEjercicios());
        pestanas.addTab("Nivel 1 - Básico", panelNivel1());
        pestanas.addTab("Nivel 2 - Intermedio", panelNivel2());
        pestanas.addTab("Nivel 3 - Swing", panelNivel3());

        consola.setEditable(false);
        consola.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JButton bLimpiar = new JButton("Limpiar consola");
        bLimpiar.addActionListener(e -> consola.setText(""));
        JPanel panelConsola = new JPanel(new BorderLayout());
        panelConsola.setBorder(BorderFactory.createTitledBorder(
                "Consola  -  archivos en: " + new File(".").getAbsoluteFile().getParent()));
        panelConsola.add(new JScrollPane(consola), BorderLayout.CENTER);
        panelConsola.add(bLimpiar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pestanas, panelConsola);
        split.setResizeWeight(0.55);
        add(split);

        redirigirConsola();
        setSize(new Dimension(860, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    // ------------------------- Pestañas -------------------------

    // Los tres ejercicios de la diapositiva "Para practicar".
    private JPanel panelEjercicios() {
        JPanel p = nuevoPanel();
        fila(p, "Ejercicio 1 - Guardar nombres", "FileWriter: 5 nombres en alumnos.txt, uno por línea.",
                false, () -> Ejercicio1_GuardarNombres.main(SIN_ARGS));
        fila(p, "Ejercicio 2 - Leer nombres", "BufferedReader + UTF-8, con ñ y tildes.",
                false, () -> Ejercicio2_LeerNombres.main(SIN_ARGS));
        fila(p, "Ejercicio 3 - Dos hilos", "Runnable: uno cuenta 1..5 y otro muestra A..E.",
                false, () -> Ejercicio3_DosHilos.main(SIN_ARGS));
        return cerrar(p);
    }

    // Un caso por cada clase vista en las diapositivas.
    private JPanel panelNivel1() {
        JPanel p = nuevoPanel();
        fila(p, "01 - Escribir bytes", "FileOutputStream + getBytes(\"utf-8\").", false,
                () -> Caso01_EscribirBytes.main(SIN_ARGS));
        fila(p, "02 - Leer bytes", "FileInputStream: read() devuelve números y -1 al final.", false,
                () -> Caso02_LeerBytes.main(SIN_ARGS));
        fila(p, "03 - El problema de la ñ", "Byte por byte (AÃ±o) vs como caracteres (Año).", false,
                () -> Caso03_ProblemaEnie.main(SIN_ARGS));
        fila(p, "04 - Escribir texto", "FileWriter: reemplazar vs agregar (true).", false,
                () -> Caso04_EscribirTexto.main(SIN_ARGS));
        fila(p, "05 - Leer texto", "FileReader carácter por carácter y sus códigos.", false,
                () -> Caso05_LeerTexto.main(SIN_ARGS));
        fila(p, "06 - Leer por líneas", "FileInputStream + InputStreamReader + BufferedReader.", false,
                () -> Caso06_LeerLineas.main(SIN_ARGS));
        fila(p, "07 - extends Thread", "La clase es el hilo; usa getName().", false,
                () -> Caso07_ExtendsThread.main(SIN_ARGS));
        fila(p, "08 - implements Runnable", "La clase es una tarea que recibe un Thread.", false,
                () -> Caso08_ImplementsRunnable.main(SIN_ARGS));
        return cerrar(p);
    }

    // Casos que combinan varias clases o comparan formas de trabajar.
    private JPanel panelNivel2() {
        JPanel p = nuevoPanel();
        fila(p, "09 - Copiar archivo", "Imagen/PDF byte a byte vs por bloques, con tiempos.", false,
                () -> Caso09_CopiarArchivo.main(SIN_ARGS));
        fila(p, "10 - Registro de notas", "Escribir, leer, separar con split y generar un reporte.", false,
                () -> Caso10_RegistroNotas.main(SIN_ARGS));
        fila(p, "11 - Analizar texto", "Líneas, palabras, vocales, ñ/tildes, palabra más repetida.", false,
                () -> Caso11_AnalizarTexto.main(SIN_ARGS));
        fila(p, "12 - run() vs start()", "Por qué run() no crea un hilo nuevo.", false,
                () -> Caso12_RunVsStart.main(SIN_ARGS));
        fila(p, "13 - Tarea compartida", "Ventajas de Runnable: heredar de otra clase y reusar la tarea.", false,
                () -> Caso13_TareaCompartida.main(SIN_ARGS));
        fila(p, "14 - Hilos y archivos", "Dos hilos escriben pares.txt e impares.txt a la vez.", false,
                () -> Caso14_HilosYArchivos.main(SIN_ARGS));
        return cerrar(p);
    }

    // Formularios que mezclan archivos, hilos y botones.
    private JPanel panelNivel3() {
        JPanel p = nuevoPanel();
        fila(p, "15 - Formulario de alumnos", "Guardar, mostrar en tabla y analizar notas.", true,
                () -> Caso15_FormularioAlumnos.main(SIN_ARGS));
        fila(p, "16 - Mini editor de texto", "Abrir, guardar, ver bytes y comparar lecturas.", true,
                () -> Caso16_EditorTexto.main(SIN_ARGS));
        fila(p, "17 - Analizador de archivos", "Análisis de texto o bytes en un hilo con progreso.", true,
                () -> Caso17_AnalizadorArchivos.main(SIN_ARGS));
        fila(p, "18 - Copiador con progreso", "Copia en un hilo, con barra y botón Cancelar.", true,
                () -> Caso18_CopiadorConProgreso.main(SIN_ARGS));
        fila(p, "19 - Carrera de hilos", "Ejercicio 3 visual + historial en carrera.txt.", true,
                () -> Caso19_CarreraHilos.main(SIN_ARGS));
        return cerrar(p);
    }

    // ------------------------- Ayudantes de interfaz -------------------------

    // Panel con GridBagLayout para alinear botón, título y descripción en columnas.
    private JPanel nuevoPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return p;
    }

    // Agrega una fila: botón Ejecutar + título + descripción.
    private void fila(JPanel p, String titulo, String descripcion, boolean esVentana, Accion accion) {
        int y = p.getComponentCount() / 3;
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;

        JButton b = new JButton(esVentana ? "Abrir" : "Ejecutar");
        b.addActionListener(e -> ejecutar(titulo, esVentana, accion));
        c.gridx = 0;
        p.add(b, c);

        JLabel t = new JLabel(titulo);
        t.setFont(t.getFont().deriveFont(Font.BOLD));
        c.gridx = 1;
        p.add(t, c);

        c.gridx = 2;
        c.weightx = 1;
        p.add(new JLabel(descripcion), c);
    }

    // Empuja las filas hacia arriba agregando un espacio vacío al final.
    private JPanel cerrar(JPanel p) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = p.getComponentCount();
        c.weighty = 1;
        p.add(new JLabel(), c);
        return p;
    }

    // Ejecuta el caso: las ventanas directamente; los de consola en un hilo para no congelar el menú.
    private void ejecutar(String titulo, boolean esVentana, Accion accion) {
        if (esVentana) {
            try {
                accion.ejecutar();
            } catch (Exception ex) {
                System.out.println("Error: " + ex);
            }
            return;
        }
        System.out.println("\n================ " + titulo + " ================");
        new Thread(() -> {
            try {
                accion.ejecutar();
            } catch (Exception ex) {
                System.out.println("Error: " + ex);
            }
        }, "Caso").start();
    }

    // ------------------------- Consola dentro de la ventana -------------------------

    // Reemplaza System.out por un flujo que escribe en la consola original y en el JTextArea.
    private void redirigirConsola() {
        final PrintStream original = System.out;
        OutputStream destino = new OutputStream() {
            private ByteArrayOutputStream linea = new ByteArrayOutputStream();

            // synchronized: varios hilos de los casos imprimen al mismo tiempo.
            @Override
            public synchronized void write(int b) {
                original.write(b);
                linea.write(b);
                if (b == '\n') {
                    // Se juntan los bytes de la línea y se convierten a texto en UTF-8 (la ñ son 2 bytes).
                    final String texto = new String(linea.toByteArray(), StandardCharsets.UTF_8);
                    linea.reset();
                    SwingUtilities.invokeLater(() -> {
                        consola.append(texto);
                        consola.setCaretPosition(consola.getDocument().getLength());
                    });
                }
            }

            @Override
            public synchronized void flush() {
                original.flush();
            }
        };
        try {
            System.setOut(new PrintStream(destino, true, "UTF-8"));
        } catch (UnsupportedEncodingException ex) {
            original.println("No se pudo redirigir la consola");
        }
    }

    // Punto de entrada del proyecto (main.class en las propiedades de NetBeans).
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new MenuPrincipal().setVisible(true));
    }
}
