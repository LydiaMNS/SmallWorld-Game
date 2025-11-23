package vuecontroleur;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Observable;
import java.util.Observer;
import javax.swing.*;


import modele.jeu.Elfes;
import modele.jeu.Coup;
import modele.jeu.Jeu;
import modele.jeu.Unites;
import modele.plateau.Biome;
import modele.plateau.Case;
import modele.plateau.Plateau;


/** Cette classe a deux fonctions :
 *  (1) Vue : proposer une représentation graphique de l'application (cases graphiques, etc.)
 *  (2) Controleur : écouter les évènements clavier et déclencher le traitement adapté sur le modèle (clic position départ -> position arrivée pièce))
 *
 */
public class VueControleur extends JFrame implements Observer {
    private Plateau plateau; // référence sur une classe de modèle : permet d'accéder aux données du modèle pour le rafraichissement, permet de communiquer les actions clavier (ou souris)
    private Jeu jeu;
    private final int sizeX; // taille de la grille affichée
    private final int sizeY;
    private static final int pxCase = 100; // nombre de pixel par case
    // icones affichées dans la grille
    private Image icoElfes;
    // Images des biomes
    private Image icoDesert;
    private Image icoForet;
    private Image icoMontagne;
    private Image icoPlaine;

    private JComponent grilleIP;
    private Case caseClic1; // mémorisation des cases cliquées
    private Case caseClic2;


    private ImagePanel[][] tabIP; // cases graphique (au moment du rafraichissement, chaque case va être associée à une icône background et front, suivant ce qui est présent dans le modèle)


    public VueControleur(Jeu _jeu) {
        jeu = _jeu;
        plateau = jeu.getPlateau();
        sizeX = plateau.SIZE_X;
        sizeY = plateau.SIZE_Y;



        chargerLesIcones();
        placerLesComposantsGraphiques();

        plateau.addObserver(this);

        mettreAJourAffichage();

    }


    private void chargerLesIcones() {
        // Chargement des images de biomes
        icoDesert = new ImageIcon("./data/terrain/desert.png").getImage();
        icoForet = new ImageIcon("./data/terrain/forest.png").getImage();
        icoMontagne = new ImageIcon("./data/terrain/moutain.png").getImage();
        icoPlaine = new ImageIcon("./data/terrain/plain.png").getImage();

        // Chargement des images d'unités
        icoElfes = new ImageIcon("./data/units/unit_red.png").getImage();
    }



    private void placerLesComposantsGraphiques() {
        setTitle("Smallworld");
        setResizable(true);
        setSize(sizeX * pxCase, sizeX * pxCase);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // permet de terminer l'application à la fermeture de la fenêtre

        grilleIP = new JPanel(new GridLayout(sizeY, sizeX)); // grilleJLabels va contenir les cases graphiques et les positionner sous la forme d'une grille


        tabIP = new ImagePanel[sizeX][sizeY];

        for (int y = 0; y < sizeY; y++) {
            for (int x = 0; x < sizeX; x++) {
                ImagePanel iP = new ImagePanel();

                tabIP[x][y] = iP; // on conserve les cases graphiques dans tabJLabel pour avoir un accès pratique à celles-ci (voir mettreAJourAffichage() )

                final int xx = x; // permet de compiler la classe anonyme ci-dessous
                final int yy = y;
                // écouteur de clics
                iP.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {

                        if (caseClic1 == null) {
                            caseClic1 = plateau.getCases()[xx][yy];
                        } else {
                            caseClic2 = plateau.getCases()[xx][yy];
                            jeu.envoyerCoup(new Coup(caseClic1, caseClic2));
                            caseClic1 = null;
                            caseClic2 = null;
                        }

                    }
                });



                grilleIP.add(iP);
            }
        }
        add(grilleIP);
    }


    /**
     * Il y a une grille du côté du modèle ( jeu.getGrille() ) et une grille du côté de la vue (tabIP)
     */
    private void mettreAJourAffichage() {


        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                Case c = plateau.getCases()[x][y];

                if (c != null) {
                    // Afficher le biome de la case
                    Biome biome = c.getBiome();
                    Image imageBiome = null;

                    // Sélection de l'image selon le biome
                    if (biome == Biome.DESERT) {
                        imageBiome = icoDesert;
                    } else if (biome == Biome.FORET) {
                        imageBiome = icoForet;
                    } else if (biome == Biome.MONTAGNE) {
                        imageBiome = icoMontagne;
                    } else if (biome == Biome.PLAINE) {
                        imageBiome = icoPlaine;
                    }

                    if (imageBiome != null) {
                        tabIP[x][y].setBackground(imageBiome);
                    }

                    // Réinitialiser l'unité
                    tabIP[x][y].setFront(null);

                    // Afficher l'unité si présente
                    Unites u = c.getUnites();
                    int nombreUnites = c.getNombreUnites();  // Lecture du nombre d'unités (frontend)

                    if (u instanceof Elfes && nombreUnites > 0) {
                        tabIP[x][y].setFront(icoElfes);
                        // TODO: Afficher le nombre d'unités (ex: "x3") sur la case
                    }
                }

            }
        }
        grilleIP.repaint();


    }

    @Override
    public void update(Observable o, Object arg) {

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                mettreAJourAffichage();
            }
        });

    }
}
