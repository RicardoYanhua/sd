/*
 CASO 16 - Mini editor de texto (Swing + todas las clases de archivos)

 Botones:
   Abrir           -> BufferedReader + InputStreamReader UTF-8 (lee bien la ñ)
   Guardar         -> FileWriter (escribe el String completo)
   Ver bytes       -> FileInputStream: muestra los números de cada byte
   Comparar lectura-> la misma lectura byte por byte vs como caracteres (problema de la ñ)
 La barra inferior cuenta líneas, caracteres y bytes en UTF-8 mientras escribes.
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
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Caso16_EditorTexto extends JFrame {

    private JTextArea area = new JTextArea();
    private JLabel lblEstado = new JLabel(" ");
    private File archivoActual = null;   // null = documento nuevo, aún sin guardar

    // Constructor: arma la barra de botones, el área de texto y la barra de estado.
    public Caso16_EditorTexto() {
        super("Caso 16 - Mini editor de texto");
        construirInterfaz();
        area.setText("Escribe aquí. Prueba con: Año, canción, pingüino, ÑANDÚ\n");
        setSize(720, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    // Crea la interfaz y conecta cada botón con su método.
    private void construirInterfaz() {
        JToolBar barra = new JToolBar();
        barra.setFloatable(false);
        JButton bNuevo = new JButton("Nuevo");
        JButton bAbrir = new JButton("Abrir");
        JButton bGuardar = new JButton("Guardar");
        JButton bGuardarComo = new JButton("Guardar como");
        JButton bBytes = new JButton("Ver bytes");
        JButton bComparar = new JButton("Comparar lectura");
        barra.add(bNuevo);
        barra.add(bAbrir);
        barra.add(bGuardar);
        barra.add(bGuardarComo);
        barra.addSeparator();
        barra.add(bBytes);
        barra.add(bComparar);

        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        lblEstado.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(lblEstado, BorderLayout.SOUTH);

        bNuevo.addActionListener(e -> { area.setText(""); archivoActual = null; actualizarEstado(); });
        bAbrir.addActionListener(e -> abrir());
        bGuardar.addActionListener(e -> guardar(false));
        bGuardarComo.addActionListener(e -> guardar(true));
        bBytes.addActionListener(e -> verBytes());
        bComparar.addActionListener(e -> compararLectura());

        // DocumentListener: avisa cada vez que cambia el texto, para actualizar los contadores.
        area.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actualizarEstado(); }
            public void removeUpdate(DocumentEvent e) { actualizarEstado(); }
            public void changedUpdate(DocumentEvent e) { actualizarEstado(); }
        });
    }

    // Muestra nombre del archivo, líneas, caracteres y bytes que ocuparía en UTF-8.
    private void actualizarEstado() {
        String t = area.getText();
        int bytes = t.getBytes(StandardCharsets.UTF_8).length;
        String nombre = archivoActual == null ? "(sin guardar)" : archivoActual.getName();
        lblEstado.setText(nombre + "   |   Líneas: " + area.getLineCount()
                + "   Caracteres: " + t.length() + "   Bytes UTF-8: " + bytes
                + (bytes > t.length() ? "   (hay letras de 2 bytes: ñ, tildes...)" : ""));
    }

    // Elige un archivo y lo carga línea por línea con BufferedReader en UTF-8.
    private void abrir() {
        JFileChooser fc = new JFileChooser(new File("."));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = fc.getSelectedFile();
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), "utf-8"));
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = in.readLine()) != null) {
                sb.append(linea).append("\n");   // readLine quita el salto: se vuelve a poner
            }
            in.close();
            archivoActual = file;
            area.setText(sb.toString());
            area.setCaretPosition(0);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir: " + ex.getMessage());
        }
    }

    // Guarda el texto con FileWriter; si es nuevo o se pidió "como", pregunta dónde.
    private void guardar(boolean preguntar) {
        if (archivoActual == null || preguntar) {
            JFileChooser fc = new JFileChooser(new File("."));
            fc.setSelectedFile(new File("mi_texto.txt"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            archivoActual = fc.getSelectedFile();
        }
        try {
            FileWriter fw = new FileWriter(archivoActual);   // reemplaza el contenido
            fw.write(area.getText());                       // write recibe el String completo
            fw.close();
            actualizarEstado();
            JOptionPane.showMessageDialog(this, "Guardado en:\n" + archivoActual.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage());
        }
    }

    // Lee el archivo guardado con FileInputStream y muestra cada byte como número.
    private void verBytes() {
        if (!hayArchivo()) return;
        StringBuilder sb = new StringBuilder();
        int b, cant = 0, mayores = 0;
        try {
            FileInputStream fis = new FileInputStream(archivoActual);
            while ((b = fis.read()) != -1 && cant < 3000) {   // límite para no llenar la ventana
                // Los bytes >= 128 son parte de una letra de 2 bytes (ñ, á...): se marcan con [ ]
                sb.append(b >= 128 ? "[" + b + "]" : String.valueOf(b)).append(' ');
                if (b >= 128) mayores++;
                if (b == 10) sb.append('\n');   // 10 = '\n': se respeta el salto para leer mejor
                cant++;
            }
            fis.close();
        } catch (IOException ex) {
            sb.append("Error: ").append(ex.getMessage());
        }
        mostrarDialogo("Bytes de " + archivoActual.getName(),
                "Bytes mostrados: " + cant + "   ([n] = byte de una letra especial: " + mayores + ")\n\n" + sb);
    }

    // Lee el archivo de las dos formas y las muestra lado a lado.
    private void compararLectura() {
        if (!hayArchivo()) return;
        StringBuilder porBytes = new StringBuilder();
        StringBuilder porCaracteres = new StringBuilder();
        try {
            FileInputStream fis = new FileInputStream(archivoActual);
            int b;
            while ((b = fis.read()) != -1) {
                porBytes.append((char) b);   // cada byte -> una letra: la ñ se rompe
            }
            fis.close();

            InputStreamReader isr = new InputStreamReader(new FileInputStream(archivoActual), "utf-8");
            int c;
            while ((c = isr.read()) != -1) {
                porCaracteres.append((char) c);   // UTF-8 junta los 2 bytes en una letra
            }
            isr.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            return;
        }
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.add(panelTexto("FileInputStream (byte por byte)", porBytes.toString()));
        p.add(panelTexto("InputStreamReader UTF-8", porCaracteres.toString()));
        p.setPreferredSize(new Dimension(700, 320));
        JOptionPane.showMessageDialog(this, p, "Comparar lectura", JOptionPane.PLAIN_MESSAGE);
    }

    // Comprueba que el texto esté guardado en un archivo antes de leer sus bytes.
    private boolean hayArchivo() {
        if (archivoActual == null || !archivoActual.exists()) {
            JOptionPane.showMessageDialog(this, "Primero guarda o abre un archivo.");
            return false;
        }
        return true;
    }

    // Crea un área de texto con título, de solo lectura.
    private JScrollPane panelTexto(String titulo, String texto) {
        JTextArea t = new JTextArea(texto);
        t.setEditable(false);
        t.setLineWrap(true);
        t.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createTitledBorder(titulo));
        return sp;
    }

    // Muestra un texto largo en una ventana emergente con barra de desplazamiento.
    private void mostrarDialogo(String titulo, String texto) {
        JScrollPane sp = panelTexto(titulo, texto);
        sp.setPreferredSize(new Dimension(640, 360));
        JOptionPane.showMessageDialog(this, sp, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    // Aplica el tema y abre el editor.
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new Caso16_EditorTexto().setVisible(true));
    }
}
