package vuecontroleur;

import javax.swing.*;
import java.awt.*;

public class ImagePanel extends JPanel {
    private Image imgBackground;
    private Image imgFront;
    private int nombreUnites = 0;  // Nombre d'unités à afficher

    public void setBackground(Image _imgBackground) {
        imgBackground = _imgBackground;
    }

    public void setFront(Image _imgFront) {
        imgFront = _imgFront;
    }

    public void setNombreUnites(int nombre) {
        nombreUnites = nombre;
        repaint();  // Forcer le redessin après changement
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        // cadre
        g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 1, 1);

        if (imgBackground != null) {
            g2d.drawImage(imgBackground, 2, 2, getWidth()-4, getHeight()-4, this);
        }

        if (imgFront != null) {
            g2d.drawImage(imgFront, 10, 10, (int) (getWidth()*0.5), (int) (getHeight()*0.5), this);
        }

        // Afficher le nombre d'unités si >= 1 (pour test, on affiche même pour 1 unité)
        if (nombreUnites >= 1) {
            String texte = "x" + nombreUnites;
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            FontMetrics fm = g2d.getFontMetrics();

            // Positionner le texte en bas à droite de la case
            int textWidth = fm.stringWidth(texte);
            int textHeight = fm.getHeight();
            int x = getWidth() - textWidth - 8;
            int y = getHeight() - 8;

            // Dessiner un fond noir OPAQUE pour la lisibilité
            g2d.setColor(Color.BLACK);
            g2d.fillRect(x - 4, y - textHeight + 2, textWidth + 8, textHeight + 4);

            // Dessiner le texte en blanc
            g2d.setColor(Color.WHITE);
            g2d.drawString(texte, x, y);
        }

        g2d.dispose();
    }
}
