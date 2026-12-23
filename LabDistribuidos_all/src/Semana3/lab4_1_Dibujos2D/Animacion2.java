
package Semana3.lab4_1_Dibujos2D;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JFrame;
import javax.swing.JPanel;


public class Animacion2 extends JPanel {
    
    // Dibuja figuras en azul: círculos, cuadrados y una elipse.
    public void paint(Graphics g){
        Graphics2D gra = (Graphics2D)g;
        gra.setColor(Color.BLUE);
        gra.fillOval(0, 0,50,50);
        gra.drawOval(100,100, 50, 50);
        gra.fillRect(50, 50, 30, 30);
        gra.drawRect(50, 150,30,30);
        gra.draw(new Ellipse2D.Double(200,150,40,60));
    }
    
     // Crea la ventana y le agrega el panel con los dibujos.
     public static void main(String[] args) {
        JFrame form = new JFrame("Animacion");
        form.add(new Animacion2());
        form.setSize(800,600);
        form.setVisible(true);
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLocationRelativeTo(null);
    }  
    
}
