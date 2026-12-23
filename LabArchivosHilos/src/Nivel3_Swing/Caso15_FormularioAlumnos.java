/*
 CASO 15 - Formulario de alumnos (Swing + FileWriter + BufferedReader)

 Versión con ventana de los ejercicios 1 y 2, más un análisis de las notas.
   Guardar  -> FileWriter en modo agregar (true): "Nombre: nota" en registro_alumnos.txt
   Mostrar  -> FileInputStream + InputStreamReader(UTF-8) + BufferedReader -> tabla
   Analizar -> lee el archivo y calcula promedio, mayor, menor y aprobados
   Vaciar   -> FileWriter sin true: reemplaza el contenido por nada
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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class Caso15_FormularioAlumnos extends JFrame {

    private static final String ARCHIVO = "registro_alumnos.txt";

    private JTextField txtNombre = new JTextField(15);
    private JSpinner spNota = new JSpinner(new SpinnerNumberModel(11, 0, 20, 1));
    private DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Nº", "Nombre", "Nota", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int col) {
            return false;   // la tabla solo muestra, no se edita
        }
    };
    private JTextArea txtAnalisis = new JTextArea(6, 20);
    private JLabel lblEstado = new JLabel("Archivo: " + new File(ARCHIVO).getAbsolutePath());

    // Constructor: arma la ventana y carga lo que ya exista en el archivo.
    public Caso15_FormularioAlumnos() {
        super("Caso 15 - Formulario de alumnos");
        construirInterfaz();
        cargarTabla();
        setSize(620, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   // cierra solo esta ventana
    }

    // Crea los paneles: formulario arriba, tabla al centro y análisis abajo.
    private void construirInterfaz() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);
        form.add(new JLabel("Nota (0-20):"));
        form.add(spNota);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnMostrar = new JButton("Mostrar");
        JButton btnAnalizar = new JButton("Analizar");
        JButton btnVaciar = new JButton("Vaciar archivo");
        form.add(btnGuardar);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnMostrar);
        botones.add(btnAnalizar);
        botones.add(btnVaciar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.NORTH);
        norte.add(botones, BorderLayout.SOUTH);

        txtAnalisis.setEditable(false);
        txtAnalisis.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane panelAnalisis = new JScrollPane(txtAnalisis);
        panelAnalisis.setBorder(BorderFactory.createTitledBorder("Análisis"));

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(panelAnalisis, BorderLayout.CENTER);
        sur.add(lblEstado, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        // Cada botón llama a su método (expresión lambda = "cuando hagan clic, haz esto").
        btnGuardar.addActionListener(e -> guardarAlumno());
        txtNombre.addActionListener(e -> guardarAlumno());   // Enter en el campo también guarda
        btnMostrar.addActionListener(e -> cargarTabla());
        btnAnalizar.addActionListener(e -> analizar());
        btnVaciar.addActionListener(e -> vaciarArchivo());
    }

    // Valida el nombre y lo agrega al final del archivo con FileWriter.
    private void guardarAlumno() {
        String nombre = txtNombre.getText().trim();
        int nota = (Integer) spNota.getValue();

        if (nombre.isEmpty() || nombre.contains(":")) {
            JOptionPane.showMessageDialog(this, "Escribe un nombre válido (sin ':').");
            return;
        }
        try {
            FileWriter fw = new FileWriter(ARCHIVO, true);   // true = agregar, no borrar
            fw.write(nombre + ": " + nota + "\n");
            fw.close();

            txtNombre.setText("");
            txtNombre.requestFocus();
            lblEstado.setText("Guardado: " + nombre + " (" + nota + ")");
            cargarTabla();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
        }
    }

    // Lee el archivo línea por línea en UTF-8 y llena la tabla.
    private void cargarTabla() {
        modelo.setRowCount(0);   // limpia la tabla
        File file = new File(ARCHIVO);
        if (!file.exists()) {
            return;
        }
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), "utf-8"));
            String linea;
            int n = 1;
            while ((linea = in.readLine()) != null) {
                String[] p = linea.split(":");   // "Begoña: 20" -> nombre y nota
                if (p.length == 2) {
                    int nota = Integer.parseInt(p[1].trim());
                    modelo.addRow(new Object[]{n++, p[0].trim(), nota, nota >= 11 ? "Aprobado" : "Desaprobado"});
                }
            }
            in.close();
        } catch (IOException | NumberFormatException ex) {
            lblEstado.setText("Error al leer: " + ex.getMessage());
        }
    }

    // Recorre las notas del archivo y muestra las estadísticas.
    private void analizar() {
        cargarTabla();   // se analiza lo que está en el ARCHIVO, no lo que se escribió en pantalla
        int filas = modelo.getRowCount();
        if (filas == 0) {
            txtAnalisis.setText("No hay alumnos registrados.");
            return;
        }
        int suma = 0, aprobados = 0, iMayor = 0, iMenor = 0;
        for (int i = 0; i < filas; i++) {
            int nota = (Integer) modelo.getValueAt(i, 2);
            suma += nota;
            if (nota >= 11) aprobados++;
            if (nota > (Integer) modelo.getValueAt(iMayor, 2)) iMayor = i;
            if (nota < (Integer) modelo.getValueAt(iMenor, 2)) iMenor = i;
        }
        txtAnalisis.setText(String.format(
                "Alumnos:     %d%nPromedio:    %.2f%nNota mayor:  %s (%s)%nNota menor:  %s (%s)%n"
                + "Aprobados:   %d (%.0f%%)%nDesaprobados: %d",
                filas, (double) suma / filas,
                modelo.getValueAt(iMayor, 1), modelo.getValueAt(iMayor, 2),
                modelo.getValueAt(iMenor, 1), modelo.getValueAt(iMenor, 2),
                aprobados, aprobados * 100.0 / filas, filas - aprobados));
    }

    // Pide confirmación y deja el archivo vacío (FileWriter sin "true" reemplaza todo).
    private void vaciarArchivo() {
        int r = JOptionPane.showConfirmDialog(this, "¿Borrar todos los alumnos del archivo?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            try {
                new FileWriter(ARCHIVO).close();
                cargarTabla();
                txtAnalisis.setText("");
                lblEstado.setText("Archivo vaciado.");
            } catch (IOException ex) {
                lblEstado.setText("Error: " + ex.getMessage());
            }
        }
    }

    // Aplica el tema FlatLaf y abre la ventana en el hilo de Swing.
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new Caso15_FormularioAlumnos().setVisible(true));
    }
}
