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
    private Plateau plateau; // référence sur une classe de modèle : permet d'accéder aux données du modèle pour le rafraichissement, permet de communiquer les actions clavier (ou souris)
    private Jeu jeu;
    private final int sizeX; // taille de la grille affichée
    private final int sizeY;
    private static final int pxCase = 100; // nombre de pixel par case
    // icones affichées dans la grille
    private Image icoElfes;
    // Étape 5 : Images d'unités par joueur (couleurs différentes)
    private Image icoUniteJ1;  // Image pour le joueur 1
    private Image icoUniteJ2;  // Image pour le joueur 2
    // Images des biomes
    private Image icoDesert;
    private Image icoForet;
    private Image icoMontagne;
    private Image icoPlaine;

    private JComponent grilleIP;
    private Case caseClic1; // mémorisation des cases cliquées
    private Case caseClic2;
    private Case caseSelectionnee;  // Étape 5 : Case actuellement sélectionnée
    private Unites uniteSelectionnee;  // Étape 6 : Unité actuellement sélectionnée (pour gérer déplacement puis attaque)
    private java.util.List<Case> casesAccessibles;  // Étape 5 : Liste des cases accessibles
    private java.util.List<Case> casesAttaquables = new java.util.ArrayList<>();  // Étape 6 : Liste des cases qu'on peut attaquer
    private boolean uniteADeplacee = false;  // Étape 6 : Indique si l'unité sélectionnée a déjà été déplacée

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

        // Étape 5 : Charger des images différentes pour chaque joueur
        icoUniteJ1 = new ImageIcon("./data/units/unit_blue.png").getImage();   // Joueur 1 = Bleu
        icoUniteJ2 = new ImageIcon("./data/units/unit_red.png").getImage();    // Joueur 2 = Rouge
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
                        Case caseCliquee = plateau.getCases()[xx][yy];

                        // Étape 6 : Gestion selon les règles : déplacement puis attaque possible
                        if (caseClic1 == null) {
                            // Premier clic : sélectionner une unité
                            if (caseCliquee.getNombreUnites() > 0 &&
                                    caseCliquee.contientUniteDuJoueur(jeu.getJoueurActif())) {
                                caseClic1 = caseCliquee;
                                caseSelectionnee = caseClic1;
                                uniteSelectionnee = caseClic1.getUniteNonJouee();
                                uniteADeplacee = false;  // Pas encore déplacée

                                // Obtenir les cases accessibles depuis cette case
                                casesAccessibles = jeu.getCasesAccessibles(caseClic1);

                                // Étape 6 : Obtenir aussi les cases attaquables
                                casesAttaquables = jeu.getCasesAttaquables(caseClic1);

                                // Debug : afficher le nombre de cases attaquables trouvées
                                System.out.println("DEBUG: Cases attaquables trouvées: " +
                                        (casesAttaquables != null ? casesAttaquables.size() : 0));

                                // Mettre à jour l'affichage pour montrer les cases accessibles et attaquables
                                mettreAJourAffichage();
                            }
                        } else {
                            // Deuxième clic ou plus : déplacement ou attaque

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

                    // Étape 5 : Réinitialiser les états d'affichage
                    tabIP[x][y].setFront(null);
                    tabIP[x][y].setNombreUnites(0);
                    tabIP[x][y].setAccessible(false);
                    tabIP[x][y].setSelectionnee(false);
                    tabIP[x][y].setAttaquable(false);  // Étape 6 : Réinitialiser aussi (important !)

                    // Afficher l'unité si présente
                    Unites u = c.getUnites();
                    int nombreUnites = c.getNombreUnites();

                    if (u instanceof Elfes && nombreUnites > 0) {
                        // Étape 5 : Afficher une couleur différente selon le propriétaire
                        Joueur proprietaire = u.getProprietaire();
                        if (proprietaire == jeu.getJoueur1()) {
                            tabIP[x][y].setFront(icoUniteJ1);  // Joueur 1 = Bleu
                        } else if (proprietaire == jeu.getJoueur2()) {
                            tabIP[x][y].setFront(icoUniteJ2);  // Joueur 2 = Rouge
                        } else {
                            tabIP[x][y].setFront(icoElfes);  // Par défaut
                        }
                        tabIP[x][y].setNombreUnites(nombreUnites);
                    }
                }
            }
        }

        // Étape 5 : Afficher la case sélectionnée et les cases accessibles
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

        // Étape 6 : Afficher les cases attaquables (fond rouge/orange)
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

    // Étape 5 : Méthode utilitaire pour obtenir la position d'une case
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
