/*
 CASO 18 - Copiador de archivos con barra de progreso y botón Cancelar

 - La copia se hace con FileInputStream / FileOutputStream (sirve para cualquier archivo).
 - Se ejecuta en un hilo aparte (Runnable) para que la ventana siga respondiendo:
   mientras copia puedes mover la ventana o presionar "Cancelar".
 - Cancelar: el hilo revisa una variable "volatile" en cada bloque y se detiene solo.
 */
package Nivel3_Swing;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class Caso18_CopiadorConProgreso extends JFrame {

    private File origen, carpetaDestino;
    private JLabel lblOrigen = new JLabel("Origen: (ninguno)");
    private JLabel lblDestino = new JLabel("Destino: (ninguno)");
    private JLabel lblEstado = new JLabel("Elige un archivo y una carpeta.");
    private JProgressBar barra = new JProgressBar(0, 100);
    private JButton bOrigen = new JButton("Elegir archivo...");
    private JButton bDestino = new JButton("Elegir carpeta...");
    private JButton bCopiar = new JButton("Copiar");
    private JButton bCancelar = new JButton("Cancelar");
    private JCheckBox chkLento = new JCheckBox("Modo lento", true);

    // volatile: lo cambia el hilo de Swing (botón) y lo lee el hilo que copia.
    private volatile boolean cancelado = false;
    private volatile boolean lento = true;

    // Constructor: arma la ventana.
    public Caso18_CopiadorConProgreso() {
        super("Caso 18 - Copiador con hilo");
        construirInterfaz();
        setSize(560, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    // Filas con etiquetas y botones, y la barra de progreso.
    private void construirInterfaz() {
        JPanel centro = new JPanel(new GridLayout(4, 1, 4, 4));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centro.add(fila(bOrigen, lblOrigen));
        centro.add(fila(bDestino, lblDestino));
        barra.setStringPainted(true);
        centro.add(barra);
        centro.add(lblEstado);

        JPanel sur = new JPanel();
        sur.add(chkLento);
        sur.add(bCopiar);
        sur.add(bCancelar);

        add(centro, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        bOrigen.addActionListener(e -> elegir(false));
        bDestino.addActionListener(e -> elegir(true));
        bCopiar.addActionListener(e -> iniciarCopia());
        bCancelar.addActionListener(e -> cancelado = true);   // solo avisa; el hilo se detiene solo
        bCancelar.setEnabled(false);
    }

    // Une un botón y una etiqueta en una fila.
    private JPanel fila(JButton b, JLabel l) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.add(b, BorderLayout.WEST);
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    // Selector de archivo (origen) o de carpeta (destino).
    private void elegir(boolean carpeta) {
        JFileChooser fc = new JFileChooser(new File("."));
        fc.setFileSelectionMode(carpeta ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            if (carpeta) {
                carpetaDestino = fc.getSelectedFile();
                lblDestino.setText("Destino: " + carpetaDestino.getAbsolutePath());
            } else {
                origen = fc.getSelectedFile();
                lblOrigen.setText("Origen: " + origen.getName() + " (" + origen.length() / 1024 + " KB)");
            }
        }
    }

    // Valida, prepara la ventana y lanza el hilo copiador.
    private void iniciarCopia() {
        if (origen == null || carpetaDestino == null) {
            lblEstado.setText("Falta elegir el archivo o la carpeta.");
            return;
        }
        File destino = new File(carpetaDestino, "copia_" + origen.getName());
        cancelado = false;
        lento = chkLento.isSelected();
        bCopiar.setEnabled(false);
        bCancelar.setEnabled(true);
        barra.setValue(0);

        Thread hilo = new Thread(new TareaCopiar(origen, destino), "Copiador");
        hilo.start();
    }

    // Tarea que copia por bloques y va informando el avance.
    private class TareaCopiar implements Runnable {

        private File desde, hacia;

        // Constructor: archivos de origen y destino.
        TareaCopiar(File desde, File hacia) {
            this.desde = desde;
            this.hacia = hacia;
        }

        // Copia bloque a bloque; en cada vuelta revisa si se pidió cancelar.
        @Override
        public void run() {
            long total = desde.length(), copiados = 0;
            long inicio = System.currentTimeMillis();
            try {
                FileInputStream fis = new FileInputStream(desde);
                FileOutputStream fos = new FileOutputStream(hacia);
                byte[] bloque = new byte[lento ? 1024 : 8192];
                int n;
                while ((n = fis.read(bloque)) != -1 && !cancelado) {
                    fos.write(bloque, 0, n);
                    copiados += n;
                    final int pct = total == 0 ? 100 : (int) (copiados * 100 / total);
                    final long kb = copiados / 1024;
                    // La barra es de Swing: se actualiza a través de invokeLater.
                    SwingUtilities.invokeLater(() -> {
                        barra.setValue(pct);
                        lblEstado.setText("Copiando... " + kb + " KB");
                    });
                    if (lento) Thread.sleep(2);
                }
                fis.close();
                fos.close();
            } catch (IOException | InterruptedException ex) {
                finalizar("Error: " + ex.getMessage());
                return;
            }

            if (cancelado) {
                hacia.delete();   // la copia quedó incompleta: se borra
                finalizar("Copia cancelada. Se eliminó el archivo incompleto.");
            } else {
                long ms = System.currentTimeMillis() - inicio;
                boolean ok = hacia.length() == desde.length();
                finalizar("Listo en " + ms + " ms. Tamaños iguales: " + (ok ? "sí" : "NO")
                        + " -> " + hacia.getName());
            }
        }
    }

    // Muestra el mensaje final y restaura los botones (desde cualquier hilo).
    private void finalizar(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            lblEstado.setText(mensaje);
            bCopiar.setEnabled(true);
            bCancelar.setEnabled(false);
        });
    }

    // Aplica el tema y abre la ventana.
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new Caso18_CopiadorConProgreso().setVisible(true));
    }
}
