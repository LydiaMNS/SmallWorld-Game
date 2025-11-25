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
import modele.jeu.Joueur;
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

    // Étape 4 : Composants pour l'affichage des informations de tour
    private JPanel panelInfo;  // Panneau d'information en haut
    private JLabel labelJoueurActif;  // Affiche le joueur actif
    private JLabel labelNumeroTour;    // Affiche le numéro de tour
    private JLabel labelScoreJ1;       // Affiche le score du joueur 1
    private JLabel labelScoreJ2;       // Affiche le score du joueur 2
    private JButton boutonTerminerTour; // Bouton pour terminer le tour

    private ImagePanel[][] tabIP; // cases graphique (au moment du rafraichissement, chaque case va être associée à une icône background et front, suivant ce qui est présent dans le modèle)


    public VueControleur(Jeu _jeu) {
        jeu = _jeu;
        plateau = jeu.getPlateau();
        sizeX = plateau.SIZE_X;
        sizeY = plateau.SIZE_Y;



        chargerLesIcones();
        placerLesComposantsGraphiques();

        plateau.addObserver(this);
        jeu.addTourObserver(this);  // Étape 4 : Observer aussi le jeu pour les changements de tour

        mettreAJourAffichage();
        mettreAJourInformationsTour();  // Étape 4 : Afficher les informations initiales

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
        setSize(sizeX * pxCase, sizeX * pxCase + 100); // Étape 4 : Augmenter la hauteur pour le panneau d'info
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // permet de terminer l'application à la fermeture de la fenêtre

        // Étape 4 : Créer le panneau d'information en haut
        panelInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelInfo.setBorder(BorderFactory.createTitledBorder("Informations de Partie"));

        labelJoueurActif = new JLabel("Joueur actif: -");
        labelNumeroTour = new JLabel("Tour: -");
        labelScoreJ1 = new JLabel("J1: 0 pts");
        labelScoreJ2 = new JLabel("J2: 0 pts");

        boutonTerminerTour = new JButton("Terminer le tour");
        boutonTerminerTour.addActionListener(e -> {
            jeu.terminerTourManuellement();
        });

        panelInfo.add(labelJoueurActif);
        panelInfo.add(labelNumeroTour);
        panelInfo.add(new JSeparator(SwingConstants.VERTICAL));
        panelInfo.add(labelScoreJ1);
        panelInfo.add(labelScoreJ2);
        panelInfo.add(new JSeparator(SwingConstants.VERTICAL));
        panelInfo.add(boutonTerminerTour);

        add(panelInfo, BorderLayout.NORTH);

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
        add(grilleIP, BorderLayout.CENTER);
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
                    tabIP[x][y].setNombreUnites(0);  // Réinitialiser le compteur

                    // Afficher l'unité si présente
                    Unites u = c.getUnites();
                    int nombreUnites = c.getNombreUnites();  // Lecture du nombre d'unités (frontend)

                    if (u instanceof Elfes && nombreUnites > 0) {
                        tabIP[x][y].setFront(icoElfes);
                        tabIP[x][y].setNombreUnites(nombreUnites);  // Passer le nombre d'unités pour affichage
                    }
                }

            }
        }
        grilleIP.repaint();


    }

    /**
     * Étape 4 : Met à jour l'affichage des informations de tour
     */
    private void mettreAJourInformationsTour() {
        if (jeu != null) {
            // Afficher le joueur actif
            Joueur joueurActif = jeu.getJoueurActif();
            if (joueurActif != null) {
                labelJoueurActif.setText("Joueur actif: " + joueurActif.getPeuple() +
                        " (Terrain favori: " + joueurActif.getTerrainFavori() + ")");
                labelJoueurActif.setForeground(joueurActif == jeu.getJoueur1() ? Color.BLUE : Color.RED);
            }

            // Afficher le numéro de tour
            labelNumeroTour.setText("Tour: " + jeu.getNumeroTour() + " / " + jeu.getToursMaximum());

            // Afficher les scores
            labelScoreJ1.setText("J1 (" + jeu.getJoueur1().getPeuple() + "): " + jeu.getJoueur1().getScore() + " pts");
            labelScoreJ2.setText("J2 (" + jeu.getJoueur2().getPeuple() + "): " + jeu.getJoueur2().getScore() + " pts");
        }
    }

    @Override
    public void update(Observable o, Object arg) {

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                mettreAJourAffichage();
                mettreAJourInformationsTour();  // Étape 4 : Mettre à jour aussi les infos de tour
            }
        });

    }
}
