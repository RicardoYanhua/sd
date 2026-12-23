
package Semana3.lab4_1_Dibujos2D;

import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JFrame;
import javax.swing.JPanel;


public class Animacion3Hilos extends JPanel {

    private static final int PELOTAS_INICIALES = 5;

    // Lista de pelotas. Se agregan con clic (hilo de Swing) y se recorren al dibujar,
    // por eso se usa una lista segura para hilos.
    private final List<Pelota> pelotas = new CopyOnWriteArrayList<>();

    // Partículas compartidas: las crean los hilos de las pelotas, las mueve el hilo del main
    // y las dibuja el hilo de Swing, por eso todo acceso va dentro de synchronized.
    private final List<Particula> particulas = new ArrayList<>();
    private final Random azar = new Random();
    private int contadorHilos = 0;

    public Animacion3Hilos() {
        //setBackground(new Color(0,0,0,0));

        // Cada clic crea una pelota nueva en ese punto, con su propio hilo.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                agregarPelota(e.getX(), e.getY());
            }
        });
    }

    // ===================== Pelota: cada una corre en su propio hilo =====================
    private class Pelota implements Runnable {
        // volatile: los escribe el hilo de la pelota y los lee el hilo de Swing al dibujar.
        volatile float x, y;      // centro de la pelota
        volatile float tono;      // matiz actual (0..1) para el efecto RGB
        float vx, vy;             // velocidad en píxeles por paso
        final int radio;

        Pelota(float x, float y) {
            this.radio = 15 + azar.nextInt(20);
            this.x = x;
            this.y = y;
            this.vx = (0.8f + azar.nextFloat() * 1.2f) * (azar.nextBoolean() ? 1 : -1);
            this.vy = (0.8f + azar.nextFloat() * 1.2f) * (azar.nextBoolean() ? 1 : -1);
            this.tono = azar.nextFloat();
        }

        // Bucle del hilo: mover, revisar bordes, esperar. Igual al while(true) que antes estaba en el main.
        @Override
        public void run() {
            while (true) {
                mover();
                evaluaSentido(getWidth(), getHeight());
                try {
                    Thread.sleep(5);
                } catch (InterruptedException ex) {
                    System.out.println("Error en Sleep:  " + ex.getMessage());
                    return;
                }
            }
        }

        // Avanza la pelota un paso y avanza su color por el arcoíris.
        private void mover() {
            x += vx;
            y += vy;
            tono = (tono + 0.002f) % 1f;
        }

        // Si la pelota toca un borde del panel, rebota y lanza partículas en el punto de choque.
        private void evaluaSentido(int w, int h) {
            if (w == 0 || h == 0) return; // el panel aún no tiene tamaño

            if (x + radio >= w && vx > 0) {
                crearChoque(x + radio, y, -1, 0, tono);
                vx = -vx;
            } else if (x - radio <= 0 && vx < 0) {
                crearChoque(x - radio, y, 1, 0, tono);
                vx = -vx;
            }
            if (y + radio >= h && vy > 0) {
                crearChoque(x, y + radio, 0, -1, tono);
                vy = -vy;
            } else if (y - radio <= 0 && vy < 0) {
                crearChoque(x, y - radio, 0, 1, tono);
                vy = -vy;
            }
        }

        void dibujar(Graphics2D gra) {
            float px = x, py = y; // copia local para dibujar una posición coherente
            int d = radio * 2;

            // Sombra: varias capas semitransparentes desplazadas abajo-derecha para un borde difuminado.
            /*int desplazamiento = 8;
            for (int i = 4; i >= 1; i--) {
                gra.setColor(new Color(0, 0, 0, 25));
                gra.fill(new Ellipse2D.Float(px - radio + desplazamiento - i, py - radio + desplazamiento - i,
                                             d + i * 2, d + i * 2));
            }*/

            // Pelota con color RGB que va rotando por todo el espectro
            gra.setColor(Color.getHSBColor(tono, 1f, 1f));
            gra.fill(new Ellipse2D.Float(px - radio, py - radio, d, d));
        }
    }

    // Crea una pelota en (x, y) y arranca su hilo.
    private void agregarPelota(float x, float y) {
        Pelota p = new Pelota(x, y);
        pelotas.add(p);
        Thread hilo = new Thread(p, "Pelota-" + (++contadorHilos));
        hilo.setDaemon(true); // el hilo termina cuando se cierra la ventana
        hilo.start();
    }

    // ===================== Partículas de choque =====================

    // Una partícula de choque: posición, velocidad, vida restante y color.
    private static class Particula {
        float x, y, vx, vy;
        int vida;
        final int vidaMax;
        final Color color;

        Particula(float x, float y, float vx, float vy, int vida, Color color) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.vida = vida; this.vidaMax = vida; this.color = color;
        }
    }

    // Mueve cada partícula, le aplica gravedad y elimina las que ya se apagaron.
    private void moverParticulas(){
        synchronized (particulas) {
            Iterator<Particula> it = particulas.iterator();
            while (it.hasNext()) {
                Particula p = it.next();
                p.x += p.vx;
                p.y += p.vy;
                p.vy += 0.02f;   // gravedad
                p.vx *= 0.99f;   // rozamiento
                p.vy *= 0.99f;
                if (--p.vida <= 0) {
                    it.remove();
                }
            }
        }
    }

    // Lanza un chorro de partículas desde (x, y), empujadas en la dirección (dirX, dirY), alejándose de la pared.
    // La llaman los hilos de las pelotas, así que todo se hace dentro del bloque sincronizado.
    private void crearChoque(float x, float y, float dirX, float dirY, float tono){
        synchronized (particulas) {
            for (int i = 0; i < 25; i++) {
                double angulo = azar.nextDouble() * Math.PI * 2;
                float rapidez = 0.5f + azar.nextFloat() * 1.5f;
                float vx = (float) Math.cos(angulo) * rapidez + dirX * 1.2f;
                float vy = (float) Math.sin(angulo) * rapidez + dirY * 1.2f;
                // Color cercano al de la pelota en el momento del choque
                float t = (tono + (azar.nextFloat() - 0.5f) * 0.15f + 1f) % 1f;
                int vida = 80 + azar.nextInt(80);
                particulas.add(new Particula(x, y, vx, vy, vida, Color.getHSBColor(t, 1f, 1f)));
            }
        }
    }

    // ===================== Dibujo =====================

    // Dibuja las partículas y todas las pelotas en su posición actual.
    public void paint(Graphics g){
        super.paint(g);
        Graphics2D gra = (Graphics2D) g;
        gra.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Partículas de choque: se desvanecen y encogen según la vida que les queda
        synchronized (particulas) {
            for (Particula p : particulas) {
                float f = (float) p.vida / p.vidaMax;
                int alfa = Math.max(0, Math.min(255, (int) (255 * f)));
                gra.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alfa));
                float tam = 2 + 4 * f;
                gra.fill(new Ellipse2D.Float(p.x - tam / 2, p.y - tam / 2, tam, tam));
            }
        }

        for (Pelota p : pelotas) {
            p.dibujar(gra);
        }
    }

    // Crea la ventana, lanza las pelotas iniciales (un hilo cada una) y en el hilo del main
    // se encarga solo de mover las partículas y redibujar.
    public static void main(String[] args) {
        FlatDarkLaf.setup(); // Aplica el tema FlatLaf (oscuro) antes de crear la ventana
        JFrame form = new JFrame("Animacion - clic para agregar pelotas");
        Animacion3Hilos ani = new Animacion3Hilos();
        form.add(ani);
        form.setSize(800,600);
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLocationRelativeTo(null);
        form.setVisible(true);

        for (int i = 0; i < PELOTAS_INICIALES; i++) {
            ani.agregarPelota(100 + ani.azar.nextInt(500), 100 + ani.azar.nextInt(300));
        }

        while(true){
            ani.moverParticulas();
            ani.repaint();
            try {
                Thread.sleep(5);
            } catch (InterruptedException ex) {
                System.out.println("Error en Sleep:  "+ex.getMessage());
            }
        }
    }

}
