/*
 CASO 17 - Analizador de archivos con botones y un HILO de trabajo

 Mezcla los tres temas:
   - Analizar como TEXTO  -> BufferedReader + UTF-8: líneas, palabras, vocales, ñ/tildes, top palabras
   - Analizar BYTES       -> FileInputStream: tamaño, bytes más frecuentes, ¿texto o binario?,
                             y la "firma" del archivo (los primeros bytes dicen si es PNG, JPG, PDF...)
   - El análisis corre en un hilo aparte (Runnable): la ventana NO se congela y la barra avanza.
   - Guardar reporte      -> FileWriter
 Regla de Swing: solo el hilo de Swing toca la ventana; desde otro hilo se usa SwingUtilities.invokeLater.
 */
package Nivel3_Swing;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Caso17_AnalizadorArchivos extends JFrame {

    private File archivo = null;
    private JLabel lblArchivo = new JLabel("Ningún archivo elegido");
    private JButton bElegir = new JButton("Elegir archivo");
    private JButton bTexto = new JButton("Analizar como texto");
    private JButton bBytes = new JButton("Analizar bytes");
    private JButton bReporte = new JButton("Guardar reporte");
    private JCheckBox chkLento = new JCheckBox("Modo lento (ver el hilo trabajando)");
    private JProgressBar barra = new JProgressBar(0, 100);
    private JTextArea resultado = new JTextArea();
    private volatile boolean lento = false;   // copia del checkbox para leerla desde el otro hilo

    // Constructor: arma la ventana.
    public Caso17_AnalizadorArchivos() {
        super("Caso 17 - Analizador de archivos");
        construirInterfaz();
        setSize(760, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    // Botones arriba, resultado al centro, barra de progreso abajo.
    private void construirInterfaz() {
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(bElegir);
        fila1.add(lblArchivo);
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(bTexto);
        fila2.add(bBytes);
        fila2.add(bReporte);
        fila2.add(chkLento);
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(fila1, BorderLayout.NORTH);
        norte.add(fila2, BorderLayout.SOUTH);

        resultado.setEditable(false);
        resultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        barra.setStringPainted(true);   // muestra el % dentro de la barra

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(resultado), BorderLayout.CENTER);
        add(barra, BorderLayout.SOUTH);

        bElegir.addActionListener(e -> elegirArchivo());
        // Cada análisis se entrega como TAREA a un Thread nuevo.
        bTexto.addActionListener(e -> iniciar(new TareaAnalizarTexto()));
        bBytes.addActionListener(e -> iniciar(new TareaAnalizarBytes()));
        bReporte.addActionListener(e -> guardarReporte());
        habilitarBotones(true);
    }

    // Abre el selector de archivos (cualquier tipo: txt, png, pdf, mp3...).
    private void elegirArchivo() {
        JFileChooser fc = new JFileChooser(new File("."));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivo = fc.getSelectedFile();
            lblArchivo.setText(archivo.getName() + "  (" + archivo.length() + " bytes)");
            habilitarBotones(true);
        }
    }

    // Crea el hilo con la tarea elegida y lo inicia; bloquea botones mientras trabaja.
    private void iniciar(Runnable tarea) {
        habilitarBotones(false);
        lento = chkLento.isSelected();   // se lee aquí, en el hilo de Swing
        barra.setValue(0);
        resultado.setText("Analizando en el hilo \"Analizador\"...\n");
        Thread hilo = new Thread(tarea, "Analizador");
        hilo.start();   // el trabajo pesado se va a otro hilo; Swing sigue libre
    }

    // Activa o desactiva los botones según haya archivo y no haya análisis en curso.
    private void habilitarBotones(boolean libre) {
        bElegir.setEnabled(libre);
        bTexto.setEnabled(libre && archivo != null);
        bBytes.setEnabled(libre && archivo != null);
        bReporte.setEnabled(libre && archivo != null);
    }

    // Desde el hilo de trabajo: pide a Swing que actualice la barra.
    private void avisarProgreso(long hecho, long total) {
        final int pct = total == 0 ? 100 : (int) (hecho * 100 / total);
        SwingUtilities.invokeLater(() -> barra.setValue(Math.min(pct, 100)));
    }

    // Desde el hilo de trabajo: pide a Swing que muestre el resultado y libere los botones.
    private void terminar(String texto) {
        SwingUtilities.invokeLater(() -> {
            barra.setValue(100);
            resultado.setText(texto);
            resultado.setCaretPosition(0);
            habilitarBotones(true);
        });
    }

    // En modo lento, el hilo duerme un poco para que se vea la barra avanzar.
    private void pausaSiLento() throws InterruptedException {
        if (lento) {
            Thread.sleep(15);
        }
    }

    // ===================== Tarea 1: analizar el archivo como TEXTO =====================
    private class TareaAnalizarTexto implements Runnable {

        // Lee línea por línea en UTF-8 y acumula las estadísticas.
        @Override
        public void run() {
            int lineas = 0, vacias = 0, palabras = 0, caracteres = 0, vocales = 0, especiales = 0;
            String masLarga = "";
            long bytesLeidos = 0;
            HashMap<String, Integer> frec = new HashMap<>();
            try {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(new FileInputStream(archivo), "utf-8"));
                String linea;
                while ((linea = in.readLine()) != null) {
                    lineas++;
                    caracteres += linea.length();
                    if (linea.trim().isEmpty()) vacias++;
                    if (linea.length() > masLarga.length()) masLarga = linea;

                    for (char c : linea.toLowerCase().toCharArray()) {
                        if ("aeiouáéíóúü".indexOf(c) >= 0) vocales++;
                        if ("áéíóúüñ".indexOf(c) >= 0) especiales++;
                    }
                    for (String p : linea.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
                        if (p.length() > 2) {   // se ignoran palabras cortas: "de", "la", "y"...
                            palabras++;
                            Integer v = frec.get(p);
                            frec.put(p, v == null ? 1 : v + 1);
                        }
                    }
                    // Progreso aproximado: bytes de la línea + 1 del salto, sobre el tamaño total.
                    bytesLeidos += linea.getBytes("utf-8").length + 1;
                    avisarProgreso(bytesLeidos, archivo.length());
                    pausaSiLento();
                }
                in.close();
            } catch (IOException | InterruptedException ex) {
                terminar("Error: " + ex.getMessage());
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=== ANÁLISIS COMO TEXTO: ").append(archivo.getName()).append(" ===\n\n");
            sb.append(String.format("Líneas:            %d (vacías: %d)%n", lineas, vacias));
            sb.append(String.format("Caracteres:        %d%n", caracteres));
            sb.append(String.format("Bytes del archivo: %d%n", archivo.length()));
            sb.append(String.format("Palabras (>2 let): %d (distintas: %d)%n", palabras, frec.size()));
            sb.append(String.format("Vocales:           %d%n", vocales));
            sb.append(String.format("Con tilde o ñ:     %d%n", especiales));
            sb.append(String.format("Línea más larga:   %d caracteres%n%n", masLarga.length()));
            sb.append("Top 5 palabras:\n");
            for (Map.Entry<String, Integer> e : top(frec, 5)) {
                sb.append(String.format("   %-15s %d%n", e.getKey(), e.getValue()));
            }
            sb.append("\n(Si ves letras raras, el archivo no es de texto: prueba \"Analizar bytes\")");
            terminar(sb.toString());
        }
    }

    // ===================== Tarea 2: analizar los BYTES del archivo =====================
    private class TareaAnalizarBytes implements Runnable {

        // Lee por bloques con FileInputStream y cuenta cuántas veces aparece cada byte (0..255).
        @Override
        public void run() {
            long[] frecuencia = new long[256];
            int[] firma = new int[8];
            long total = 0, imprimibles = 0, altos = 0, ceros = 0;
            try {
                FileInputStream fis = new FileInputStream(archivo);
                byte[] bloque = new byte[4096];
                int n;
                while ((n = fis.read(bloque)) != -1) {
                    for (int i = 0; i < n; i++) {
                        int b = bloque[i] & 0xFF;   // byte (-128..127) -> número 0..255
                        if (total < firma.length) firma[(int) total] = b;   // primeros bytes
                        frecuencia[b]++;
                        if (b == 0) ceros++;
                        else if (b >= 128) altos++;
                        else if (b >= 32 || b == 9 || b == 10 || b == 13) imprimibles++;
                        total++;
                    }
                    avisarProgreso(total, archivo.length());
                    pausaSiLento();
                }
                fis.close();
            } catch (IOException | InterruptedException ex) {
                terminar("Error: " + ex.getMessage());
                return;
            }

            // Un texto casi no tiene bytes 0 ni bytes de control; un binario sí.
            boolean esTexto = total > 0 && ceros == 0 && (imprimibles + altos) * 100 / total > 95;

            StringBuilder sb = new StringBuilder();
            sb.append("=== ANÁLISIS DE BYTES: ").append(archivo.getName()).append(" ===\n\n");
            sb.append(String.format("Total de bytes:      %d (%.1f KB)%n", total, total / 1024.0));
            sb.append(String.format("Texto ASCII:         %d%n", imprimibles));
            sb.append(String.format("Bytes >= 128:        %d  (en texto UTF-8: ñ, tildes...)%n", altos));
            sb.append(String.format("Bytes en cero:       %d%n", ceros));
            sb.append("Parece:              ").append(esTexto ? "ARCHIVO DE TEXTO" : "ARCHIVO BINARIO").append("\n");
            sb.append("Primeros bytes:      ");
            for (int i = 0; i < Math.min(total, firma.length); i++) sb.append(firma[i]).append(' ');
            sb.append("\nTipo según la firma: ").append(tipoPorFirma(firma)).append("\n\n");
            sb.append("Bytes más frecuentes:\n");
            HashMap<String, Integer> mapa = new HashMap<>();
            for (int b = 0; b < 256; b++) {
                if (frecuencia[b] > 0) {
                    String letra = (b >= 33 && b <= 126) ? " '" + (char) b + "'" : (b == 32 ? " espacio" : "");
                    mapa.put(String.format("%3d%s", b, letra), (int) frecuencia[b]);
                }
            }
            for (Map.Entry<String, Integer> e : top(mapa, 8)) {
                sb.append(String.format("   %-12s %d veces%n", e.getKey(), e.getValue()));
            }
            terminar(sb.toString());
        }
    }

    // Reconoce algunos formatos por sus primeros bytes ("números mágicos").
    private static String tipoPorFirma(int[] f) {
        if (f[0] == 137 && f[1] == 80 && f[2] == 78 && f[3] == 71) return "Imagen PNG";
        if (f[0] == 255 && f[1] == 216 && f[2] == 255) return "Imagen JPG";
        if (f[0] == 37 && f[1] == 80 && f[2] == 68 && f[3] == 70) return "Documento PDF (%PDF)";
        if (f[0] == 80 && f[1] == 75 && f[2] == 3 && f[3] == 4) return "ZIP (también .docx, .xlsx, .jar)";
        if (f[0] == 71 && f[1] == 73 && f[2] == 70) return "Imagen GIF";
        if (f[0] == 73 && f[1] == 68 && f[2] == 51) return "Audio MP3 (ID3)";
        if (f[0] == 239 && f[1] == 187 && f[2] == 191) return "Texto UTF-8 con BOM";
        return "desconocido";
    }

    // Ordena un mapa de mayor a menor valor y devuelve los primeros "n".
    private static List<Map.Entry<String, Integer>> top(Map<String, Integer> mapa, int n) {
        List<Map.Entry<String, Integer>> lista = new ArrayList<>(mapa.entrySet());
        Collections.sort(lista, (a, b) -> b.getValue() - a.getValue());
        return lista.subList(0, Math.min(n, lista.size()));
    }

    // Escribe el resultado mostrado en un archivo de texto con FileWriter.
    private void guardarReporte() {
        if (resultado.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero analiza el archivo.");
            return;
        }
        File destino = new File("reporte_" + archivo.getName() + ".txt");
        try {
            FileWriter fw = new FileWriter(destino);
            fw.write(resultado.getText());
            fw.close();
            JOptionPane.showMessageDialog(this, "Reporte guardado en:\n" + destino.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // Aplica el tema y abre la ventana.
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new Caso17_AnalizadorArchivos().setVisible(true));
    }
}
