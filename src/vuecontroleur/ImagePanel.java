package vuecontroleur;

import javax.swing.*;
import java.awt.*;

public class ImagePanel extends JPanel {
    private Image imgBackground;
    private Image imgFront;
    private int nombreUnites = 0;  // Nombre d'unités à afficher
    private boolean accessible = false;  //  Indique si la case est accessible
    private boolean selectionnee = false;  //  Indique si la case est sélectionnée
    private boolean attaquable = false;  //  Indique si la case est attaquable (fond rouge/orange)

    public void setBackground(Image _imgBackground) {
        imgBackground = _imgBackground;
    }

    public void setFront(Image _imgFront) {
        imgFront = _imgFront;
    }

    public void setNombreUnites(int nombre) {
        nombreUnites = nombre;
        repaint();
    }

    // Étape 5 : Getters et setters pour l'affichage des cases accessibles
    public void setAccessible(boolean accessible) {
        this.accessible = accessible;
        repaint();
    }

    public void setSelectionnee(boolean selectionnee) {
        this.selectionnee = selectionnee;
        repaint();
    }

    // Étape 6 : Getter et setter pour les cases attaquables
    public void setAttaquable(boolean attaquable) {
        this.attaquable = attaquable;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        // Étape 5 : Afficher la bordure selon l'état de la case
        if (selectionnee) {
            // Case sélectionnée : bordure verte épaisse
            g2d.setColor(Color.GREEN);
            g2d.setStroke(new BasicStroke(4));
            g2d.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 1, 1);
        } else if (accessible) {
            // Case accessible : bordure verte fine
            g2d.setColor(Color.GREEN);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 1, 1);
        } else {
            // Case normale : bordure noire fine
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 1, 1);
        }

        // Dessiner d'abord l'image du biome
        if (imgBackground != null) {
            g2d.drawImage(imgBackground, 2, 2, getWidth()-4, getHeight()-4, this);
        }

        //  Afficher le fond rouge/orange si la case est attaquable (APRÈS le biome pour être visible)
        if (attaquable) {

            g2d.setColor(new Color(255, 100, 100, 180));
            g2d.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 1, 1);
            System.out.println("DEBUG ImagePanel: Affichage fond rouge/orange pour case attaquable");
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


            g2d.setColor(Color.WHITE);
            g2d.drawString(texte, x, y);
        }

        g2d.dispose();
    }
}
