package vuecontroleur;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Point;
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
    private Plateau plateau;
    private Jeu jeu;
    private final int sizeX; // taille de la grille affichée
    private final int sizeY;
    private static final int pxCase = 100;
    // icones affichées dans la grille
    private Image icoElfes;
    // Étape 5 : Images d'unités par joueur (couleurs différentes)
    private Image icoUniteJ1;  // Image pour le joueur 1 (bleu)
    private Image icoUniteJ2;  // Image pour le joueur 2 (rouge)
    private Image icoUniteJ3;  // Image pour le joueur 3 (vert)
    private Image icoUniteJ4;  // Image pour le joueur 4 (jaune)
    // Images des biomes
    private Image icoDesert;
    private Image icoForet;
    private Image icoMontagne;
    private Image icoPlaine;

    private JComponent grilleIP;
    private Case caseClic1; // mémorisation des cases cliquées
    private Case caseClic2;
    private Case caseSelectionnee;  //  Case actuellement sélectionnée
    private Unites uniteSelectionnee;  // Unité actuellement sélectionnée (pour gérer déplacement puis attaque)
    private java.util.List<Case> casesAccessibles;  // Liste des cases accessibles
    private java.util.List<Case> casesAttaquables = new java.util.ArrayList<>();  // Liste des cases qu'on peut attaquer
    private boolean uniteADeplacee = false;  //  Indique si l'unité sélectionnée a déjà été déplacée

    private JPanel panelInfo;
    private JLabel labelJoueurActif;  // Affiche le joueur actif
    private JLabel labelNumeroTour;    // Affiche le numéro de tour
    private JLabel labelScoreJ1;       // Affiche le score du joueur 1
    private JLabel labelScoreJ2;       // Affiche le score du joueur 2
    private JLabel labelScoreJ3 = null;       // Affiche le score du joueur 3 (si présent)
    private JLabel labelScoreJ4 = null;       // Affiche le score du joueur 4 (si présent)
    private JButton boutonTerminerTour; // Bouton pour terminer le tour

    private ImagePanel[][] tabIP;

    public VueControleur(Jeu _jeu) {
        jeu = _jeu;
        plateau = jeu.getPlateau();
        sizeX = plateau.SIZE_X;
        sizeY = plateau.SIZE_Y;



        chargerLesIcones();
        placerLesComposantsGraphiques();

        plateau.addObserver(this);
        jeu.addTourObserver(this);  //  Observer aussi le jeu pour les changements de tour

        mettreAJourAffichage();
        mettreAJourInformationsTour();  //  Afficher les informations initiales

    }


    private void chargerLesIcones() {
        // Chargement des images de biomes
        icoDesert = new ImageIcon("./data/terrain/desert.png").getImage();
        icoForet = new ImageIcon("./data/terrain/forest.png").getImage();
        icoMontagne = new ImageIcon("./data/terrain/moutain.png").getImage();
        icoPlaine = new ImageIcon("./data/terrain/plain.png").getImage();

        // Chargement des images d'unités
        icoElfes = new ImageIcon("./data/units/unit_red.png").getImage();

        // Charger des images différentes pour chaque joueur
        icoUniteJ1 = new ImageIcon("./data/units/unit_blue.png").getImage();   // Joueur 1 = Bleu
        icoUniteJ2 = new ImageIcon("./data/units/unit_red.png").getImage();    // Joueur 2 = Rouge
        icoUniteJ3 = new ImageIcon("./data/units/unit_green.png").getImage();   // Joueur 3 = Vert
        icoUniteJ4 = new ImageIcon("./data/units/unit_yellow.png").getImage();  // Joueur 4 = Jaune
    }



    private void placerLesComposantsGraphiques() {
        setTitle("Smallworld");
        setResizable(true);
        setSize(sizeX * pxCase, sizeX * pxCase + 100); //Augmenter la hauteur pour le panneau d'info
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // permet de terminer l'application à la fermeture de la fenêtre

        panelInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelInfo.setBorder(BorderFactory.createTitledBorder("Informations de Partie"));

        labelJoueurActif = new JLabel("Joueur actif: -");
        labelNumeroTour = new JLabel("Tour: -");
        labelScoreJ1 = new JLabel("J1: 0 pts");
        labelScoreJ2 = new JLabel("J2: 0 pts");

        if (jeu.getJoueur3() != null) {
            labelScoreJ3 = new JLabel("J3: 0 pts");
        }
        if (jeu.getJoueur4() != null) {
            labelScoreJ4 = new JLabel("J4: 0 pts");
        }

        boutonTerminerTour = new JButton("Terminer le tour");
        boutonTerminerTour.addActionListener(e -> {
            jeu.terminerTourManuellement();
        });

        panelInfo.add(labelJoueurActif);
        panelInfo.add(labelNumeroTour);
        panelInfo.add(new JSeparator(SwingConstants.VERTICAL));
        panelInfo.add(labelScoreJ1);
        panelInfo.add(labelScoreJ2);
        if (jeu.getJoueur3() != null) {
            panelInfo.add(labelScoreJ3);
        }
        if (jeu.getJoueur4() != null) {
            panelInfo.add(labelScoreJ4);
        }
        panelInfo.add(new JSeparator(SwingConstants.VERTICAL));
        panelInfo.add(boutonTerminerTour);

        add(panelInfo, BorderLayout.NORTH);

        grilleIP = new JPanel(new GridLayout(sizeY, sizeX)); // grilleJLabels va contenir les cases graphiques et les positionner sous la forme d'une grille

        tabIP = new ImagePanel[sizeX][sizeY];

        for (int y = 0; y < sizeY; y++) {
            for (int x = 0; x < sizeX; x++) {
                ImagePanel iP = new ImagePanel();

                tabIP[x][y] = iP; // on conserve les cases graphiques dans tabJLabel pour avoir un accès pratique à celles-ci (voir mettreAJourAffichage() )

                final int xx = x;
                final int yy = y;
                // écouteur de clics
                iP.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        Case caseCliquee = plateau.getCases()[xx][yy];
                        if (caseClic1 == null) {
                            if (caseCliquee.getNombreUnites() > 0 &&
                                    caseCliquee.contientUniteDuJoueur(jeu.getJoueurActif())) {
                                caseClic1 = caseCliquee;
                                caseSelectionnee = caseClic1;
                                uniteSelectionnee = caseClic1.getUniteNonJouee();
                                uniteADeplacee = false;  // Pas encore déplacée
                                // Obtenir les cases accessibles depuis cette case
                                casesAccessibles = jeu.getCasesAccessibles(caseClic1);
                                //  Obtenir aussi les cases attaquables
                                casesAttaquables = jeu.getCasesAttaquables(caseClic1);

                                // Debug : afficher le nombre de cases attaquables trouvées
                                System.out.println("DEBUG: Cases attaquables trouvées: " +
                                        (casesAttaquables != null ? casesAttaquables.size() : 0));
                                mettreAJourAffichage();
                            }
                        } else {

                            // Vérifier si on clique sur une case attaquable (attaque)
                            if (casesAttaquables != null && casesAttaquables.contains(caseCliquee)) {
                                // C'est une attaque !
                                Case caseActuelle = uniteADeplacee ? caseClic2 : caseClic1;
                                jeu.appliquerAttaque(caseActuelle, caseCliquee);

                                // Réinitialiser la sélection après l'attaque
                                caseClic1 = null;
                                caseClic2 = null;
                                caseSelectionnee = null;
                                uniteSelectionnee = null;
                                uniteADeplacee = false;
                                casesAccessibles = new java.util.ArrayList<>();
                                casesAttaquables = new java.util.ArrayList<>();

                                mettreAJourAffichage();
                            }
                            // Vérifier si on clique sur une case accessible (déplacement)
                            else if (casesAccessibles != null && casesAccessibles.contains(caseCliquee)) {
                                // C'est un déplacement
                                Case caseActuelle = uniteADeplacee ? caseClic2 : caseClic1;
                                jeu.appliquerDeplacement(caseActuelle, caseCliquee);

                                // Mettre à jour la sélection : l'unité est maintenant sur la nouvelle case
                                caseClic2 = caseCliquee;
                                caseSelectionnee = caseClic2;
                                uniteADeplacee = true;  // L'unité a été déplacée

                                // Mettre à jour les cases accessibles (plus de déplacement possible après)
                                casesAccessibles = new java.util.ArrayList<>();

                                // Mettre à jour les cases attaquables depuis la nouvelle position
                                casesAttaquables = jeu.getCasesAttaquables(caseClic2);

                                System.out.println("DEBUG: Unité déplacée. Cases attaquables depuis nouvelle position: " +
                                        (casesAttaquables != null ? casesAttaquables.size() : 0));

                                mettreAJourAffichage();
                            } else {
                                // Clic sur une case non valide, réinitialiser
                                System.out.println("Case non accessible ni attaquable !");
                                caseClic1 = null;
                                caseClic2 = null;
                                caseSelectionnee = null;
                                uniteSelectionnee = null;
                                uniteADeplacee = false;
                                casesAccessibles = new java.util.ArrayList<>();
                                casesAttaquables = new java.util.ArrayList<>();
                                mettreAJourAffichage();
                            }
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

                    tabIP[x][y].setFront(null);
                    tabIP[x][y].setNombreUnites(0);
                    tabIP[x][y].setAccessible(false);
                    tabIP[x][y].setSelectionnee(false);
                    tabIP[x][y].setAttaquable(false);

                    Unites u = c.getUnites();
                    int nombreUnites = c.getNombreUnites();

                    if (u instanceof Elfes && nombreUnites > 0) {
                        Joueur proprietaire = u.getProprietaire();
                        if (proprietaire == jeu.getJoueur1()) {
                            tabIP[x][y].setFront(icoUniteJ1);  // Joueur 1 = Bleu
                        } else if (proprietaire == jeu.getJoueur2()) {
                            tabIP[x][y].setFront(icoUniteJ2);  // Joueur 2 = Rouge
                        } else if (jeu.getJoueur3() != null && proprietaire == jeu.getJoueur3()) {
                            tabIP[x][y].setFront(icoUniteJ3);  // Joueur 3 = Vert
                        } else if (jeu.getJoueur4() != null && proprietaire == jeu.getJoueur4()) {
                            tabIP[x][y].setFront(icoUniteJ4);  // Joueur 4 = Jaune
                        } else {
                            tabIP[x][y].setFront(icoElfes);
                        }
                        tabIP[x][y].setNombreUnites(nombreUnites);
                    }
                }
            }
        }
        if (caseSelectionnee != null) {
            Point pSelectionnee = getPositionCase(caseSelectionnee);
            if (pSelectionnee != null) {
                tabIP[pSelectionnee.x][pSelectionnee.y].setSelectionnee(true);
            }
        }

        if (casesAccessibles != null) {
            for (Case c : casesAccessibles) {
                Point p = getPositionCase(c);
                if (p != null) {
                    tabIP[p.x][p.y].setAccessible(true);
                }
            }
        }

        //  Afficher les cases attaquables (fond rouge/orange)
        if (casesAttaquables != null) {
            System.out.println("DEBUG mettreAJourAffichage: Nombre de cases attaquables à afficher = " + casesAttaquables.size());
            for (Case c : casesAttaquables) {
                Point p = getPositionCase(c);
                if (p != null) {
                    System.out.println("DEBUG mettreAJourAffichage: Affichage case attaquable à (" + p.x + "," + p.y + ")");
                    tabIP[p.x][p.y].setAttaquable(true);
                } else {
                    System.out.println("DEBUG mettreAJourAffichage: ERREUR - Position non trouvée pour case attaquable !");
                }
            }
        } else {
            System.out.println("DEBUG mettreAJourAffichage: casesAttaquables est NULL !");
        }

        grilleIP.repaint();
    }

    //  Méthode utilitaire pour obtenir la position d'une case
    private Point getPositionCase(Case c) {
        Case[][] cases = plateau.getCases();
        for (int x = 0; x < cases.length; x++) {
            for (int y = 0; y < cases[x].length; y++) {
                if (cases[x][y] == c) {
                    return new Point(x, y);
                }
            }
        }
        return null;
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
                // Couleur selon le joueur
                if (joueurActif == jeu.getJoueur1()) {
                    labelJoueurActif.setForeground(Color.BLUE);
                } else if (joueurActif == jeu.getJoueur2()) {
                    labelJoueurActif.setForeground(Color.RED);
                } else if (jeu.getJoueur3() != null && joueurActif == jeu.getJoueur3()) {
                    labelJoueurActif.setForeground(Color.GREEN);
                } else if (jeu.getJoueur4() != null && joueurActif == jeu.getJoueur4()) {
                    labelJoueurActif.setForeground(Color.YELLOW);
                }
            }

            // Afficher le numéro de tour
            labelNumeroTour.setText("Tour: " + jeu.getNumeroTour() + " / " + jeu.getToursMaximum());

            // Afficher les scores de tous les joueurs
            labelScoreJ1.setText("J1 (" + jeu.getJoueur1().getPeuple() + "): " + jeu.getJoueur1().getScore() + " pts");
            labelScoreJ2.setText("J2 (" + jeu.getJoueur2().getPeuple() + "): " + jeu.getJoueur2().getScore() + " pts");

            if (jeu.getJoueur3() != null && labelScoreJ3 != null) {
                labelScoreJ3.setText("J3 (" + jeu.getJoueur3().getPeuple() + "): " + jeu.getJoueur3().getScore() + " pts");
            }

            if (jeu.getJoueur4() != null && labelScoreJ4 != null) {
                labelScoreJ4.setText("J4 (" + jeu.getJoueur4().getPeuple() + "): " + jeu.getJoueur4().getScore() + " pts");
            }
        }
    }

    @Override
    public void update(Observable o, Object arg) {

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                mettreAJourAffichage();
                mettreAJourInformationsTour();  // Étape 4 : Mettre à jour aussi les infos de tour

                if (jeu != null && jeu.estPartieTermineeMaintenant()) {
                    afficherFinDePartie();
                }
            }
        });

    }

    private void afficherFinDePartie() {
        Joueur gagnant = jeu.determinerGagnant();

        String message = "🎉 PARTIE TERMINÉE 🎉\n\n";
        message += "Scores finaux :\n";
        message += "Joueur 1 (" + jeu.getJoueur1().getPeuple() + "): " + jeu.getJoueur1().getScore() + " points\n";
        message += "Joueur 2 (" + jeu.getJoueur2().getPeuple() + "): " + jeu.getJoueur2().getScore() + " points\n";

        if (jeu.getJoueur3() != null) {
            message += "Joueur 3 (" + jeu.getJoueur3().getPeuple() + "): " + jeu.getJoueur3().getScore() + " points\n";
        }
        if (jeu.getJoueur4() != null) {
            message += "Joueur 4 (" + jeu.getJoueur4().getPeuple() + "): " + jeu.getJoueur4().getScore() + " points\n";
        }

        message += "\n🏆 GAGNANT : Joueur " + gagnant.getPeuple() + " avec " + gagnant.getScore() + " points !";

        JOptionPane.showMessageDialog(this, message, "Fin de Partie", JOptionPane.INFORMATION_MESSAGE);
    }
}

