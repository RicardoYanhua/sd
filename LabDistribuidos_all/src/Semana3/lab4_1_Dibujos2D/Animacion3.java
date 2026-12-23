
package Semana3.lab4_1_Dibujos2D;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JPanel;


public class Animacion3 extends JPanel {


    int cx = 50;
    int cy = 50;
    int radio = 25;
    int pasoX = 1;
    int pasoY = 1;

    // Avanza la pelota un paso en X y en Y.
    private void moverPelota(){
        cx = cx +pasoX;
        cy = cy +pasoY;
    }

    // Si la pelota llega a un borde, cambia su dirección (rebota).
    private void evaluaSentido(int w, int h){
        if (cx>(w-radio)|| cx < radio*2){
            pasoX = pasoX*-1;
        }
        if (cy>(h-radio)|| cy < radio*2){
            pasoY = pasoY*-1;
        }

    }

    // Dibuja la pelota en su posición actual.
    public void paint(Graphics g){
        super.paint(g);
        Graphics2D gra = (Graphics2D) g;
        gra.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        gra.fillOval(cx-50,cy-50, radio*2, radio*2);
    }

    // Crea la ventana y repite sin fin: mover la pelota, redibujar, esperar y revisar los bordes.
    public static void main(String[] args) {
        JFrame form = new JFrame("Animacion");
        Animacion3 ani = new Animacion3();
        form.add(ani);
        form.setSize(800,600);
        form.setVisible(true);
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLocationRelativeTo(null);

        while(true){
            ani.moverPelota();
            ani.repaint();
            try {
                Thread.sleep(5);
            } catch (InterruptedException ex) {
                System.out.println("Error en Sleep:  "+ex.getMessage());
            }
            ani.evaluaSentido(form.getWidth(),form.getHeight());
        }
    }

}
