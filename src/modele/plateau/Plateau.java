/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele.plateau;


import modele.jeu.Elfes;
import modele.jeu.Joueur;
import modele.jeu.Unites;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Observable;
import java.util.Random;


public class Plateau extends Observable {

    // Taille du plateau (peut varier selon le nombre de joueurs)
    public final int SIZE_X;
    public final int SIZE_Y;

    private HashMap<Case, Point> map = new  HashMap<Case, Point>(); // permet de récupérer la position d'une case à partir de sa référence
    private Case[][] grilleCases; // permet de récupérer une case à partir de ses coordonnées
    private Random random = new Random();

    // Constructeur avec taille personnalisée
    public Plateau(int tailleX, int tailleY) {
        this.SIZE_X = tailleX;
        this.SIZE_Y = tailleY;
        this.grilleCases = new Case[SIZE_X][SIZE_Y];
        initPlateauVide();
    }

    // Constructeur par défaut (8x8 pour compatibilité)
    public Plateau() {
        this(8, 8);
    }

    public Case[][] getCases() {
        return grilleCases;
    }

    private void initPlateauVide() {
        // Distribution équitable des biomes
        int nombreTotalCases = SIZE_X * SIZE_Y;
        int nombreBiomes = Biome.values().length;
        int nombreCasesParBiome = nombreTotalCases / nombreBiomes;
        int reste = nombreTotalCases % nombreBiomes;  // Gérer le reste pour les plateaux non-divisibles

        // Créer une liste avec le bon nombre de chaque biome
        List<Biome> listeBiomes = new ArrayList<Biome>();
        Biome[] biomesArray = Biome.values();

        for (int i = 0; i < biomesArray.length; i++) {
            Biome biome = biomesArray[i];
            int nombrePourCeBiome = nombreCasesParBiome;
            // Distribuer le reste sur les premiers biomes
            if (i < reste) {
                nombrePourCeBiome++;
            }
            for (int j = 0; j < nombrePourCeBiome; j++) {
                listeBiomes.add(biome);
            }
        }

        // Mélanger aléatoirement la liste pour une distribution équitable mais aléatoire
        Collections.shuffle(listeBiomes, random);

        // Assigner les biomes aux cases
        int index = 0;
        for (int x = 0; x < SIZE_X; x++) {
            for (int y = 0; y < SIZE_Y; y++) {
                Biome biome = listeBiomes.get(index);
                grilleCases[x][y] = new Case(this, biome);
                map.put(grilleCases[x][y], new Point(x, y));
                index++;
            }
        }
    }

    public void initialiser() {
        // Cette méthode est appelée après la création du plateau
        // Les unités initiales sont placées par placerUnitesInitiales()
        setChanged();
        notifyObservers();
    }

    public void arriverCase(Case c, Unites u) {
        c.ajouterUnite(u);
    }
    public void notifierChangement() {
        setChanged();
        notifyObservers();
    }

    public void deplacerUnite(Case c1, Case c2) {
        if (c1.getNombreUnites() > 0) {
            Unites unite = c1.getUnites();
            if (unite != null) {
                unite.allerSurCase(c2);
                setChanged();
                notifyObservers();
            }
        }
    }
    /**
     * Vérifie si deux cases sont adjacentes (4 directions : haut, bas, gauche, droite)
     * @param c1 Première case
     * @param c2 Deuxième case
     * @return true si les cases sont adjacentes, false sinon
     */
    public boolean sontAdjacentes(Case c1, Case c2) {
        Point p1 = map.get(c1);
        Point p2 = map.get(c2);

        if (p1 == null || p2 == null) {
            return false;
        }

        int diffX = Math.abs(p1.x - p2.x);
        int diffY = Math.abs(p1.y - p2.y);

        return (diffX == 1 && diffY == 0) || (diffX == 0 && diffY == 1);
    }

    /**
     * Vérifie si une case contient au moins une unité du joueur spécifié
     * @param c La case à vérifier
     * @param joueur Le joueur à vérifier
     * @return true si la case contient une unité du joueur, false sinon
     */
    public boolean contientUniteDuJoueur(Case c, Joueur joueur) {
        if (c == null || c.getNombreUnites() == 0) {
            return false;
        }

        return c.contientUniteDuJoueur(joueur);
    }

    /**
     * Vérifie si une case peut être occupée par une unité du joueur spécifié
     * Une case ne peut pas être occupée si elle contient déjà une unité du même joueur
     * @param c La case à vérifier
     * @param joueur Le joueur qui veut occuper la case
     * @return true si la case peut être occupée, false sinon
     */
    public boolean peutEtreOccupee(Case c, Joueur joueur) {
        if (c == null) {
            return false;
        }
        if (c.getNombreUnites() == 0) {
            return true;
        }

        // Si la case contient une unité d'un autre joueur, elle peut être occupée (attaque)
        if (!c.contientUniteDuJoueur(joueur)) {
            return true;
        }

        // Si la case contient une unité du même joueur, elle ne peut pas être occupée
        return false;
    }

    /**
     * Calcule la distance entre deux cases (nombre de cases adjacentes à traverser)
     * @param c1 Première case
     * @param c2 Deuxième case
     * @return La distance en nombre de cases (distance de Manhattan)
     */
    public int distanceEntreCases(Case c1, Case c2) {
        Point p1 = map.get(c1);
        Point p2 = map.get(c2);

        if (p1 == null || p2 == null) {
            return Integer.MAX_VALUE;
        }

        // Distance de Manhattan (somme des différences en x et y)
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y);
    }

    /**
     * Retourne toutes les cases accessibles depuis une case donnée pour une unité
     * @param caseDepart La case de départ
     * @param unite L'unité qui veut se déplacer
     * @return Liste des cases accessibles (adjacentes et dans la portée de mouvement)
     */
    public java.util.List<Case> getCasesAccessibles(Case caseDepart, Unites unite) {
        java.util.List<Case> casesAccessibles = new java.util.ArrayList<>();

        if (caseDepart == null || unite == null) {
            return casesAccessibles;
        }

        Point pDepart = map.get(caseDepart);
        if (pDepart == null) {
            return casesAccessibles;
        }

        int porteeMouvement = unite.getMouvement();
        Joueur proprietaire = unite.getProprietaire();

        // Parcourir toutes les cases du plateau
        for (int x = 0; x < SIZE_X; x++) {
            for (int y = 0; y < SIZE_Y; y++) {
                Case c = grilleCases[x][y];
                if (c == null || c == caseDepart) {
                    continue;  // Ignorer la case de départ
                }

                // Vérifier si la case est dans la portée de mouvement
                int distance = distanceEntreCases(caseDepart, c);
                if (distance > porteeMouvement) {
                    continue;  // Trop loin
                }

                // Vérifier si la case peut être occupée (pas d'unité du même joueur)
                if (peutEtreOccupee(c, proprietaire)) {
                    casesAccessibles.add(c);
                }
            }
        }

        return casesAccessibles;
    }

    // Étape 6 : Trouver les cases qu'on peut attaquer depuis une case donnée
    // En gros ça retourne toutes les cases adjacentes qui ont des unités ennemies
    public java.util.List<Case> getCasesAttaquables(Case caseDepart, Joueur attaquant) {
        java.util.List<Case> casesAttaquables = new java.util.ArrayList<>();

        if (caseDepart == null || attaquant == null) {
            System.out.println("DEBUG getCasesAttaquables: caseDepart ou attaquant est null");
            return casesAttaquables;  // Si y a rien on retourne vide
        }

        // On parcourt toutes les cases du plateau pour trouver celles adjacentes
        for (int x = 0; x < SIZE_X; x++) {
            for (int y = 0; y < SIZE_Y; y++) {
                Case c = grilleCases[x][y];
                if (c == null || c == caseDepart) {
                    continue;  // On skip la case de départ
                }

                // Vérifier si la case est adjacente (à côté)
                if (!sontAdjacentes(caseDepart, c)) {
                    continue;  // Pas adjacente donc on peut pas attaquer
                }

                // Vérifier si y a des unités ennemies sur cette case
                if (c.getNombreUnites() > 0) {
                    // Si la case contient des unités d'un autre joueur, on peut l'attaquer
                    if (!c.contientUniteDuJoueur(attaquant)) {
                        casesAttaquables.add(c);
                        System.out.println("DEBUG: Case attaquable trouvée à (" + x + "," + y + ") avec " +
                                c.getNombreUnites() + " unités ennemies");
                    }
                }
            }
        }

        System.out.println("DEBUG getCasesAttaquables: Total = " + casesAttaquables.size());
        return casesAttaquables;
    }


    /** Indique si p est contenu dans la grille
     */
    private boolean contenuDansGrille(Point p) {
        return p.x >= 0 && p.x < SIZE_X && p.y >= 0 && p.y < SIZE_Y;
    }

    private Case caseALaPosition(Point p) {
        Case retour = null;

        if (contenuDansGrille(p)) {
            retour = grilleCases[p.x][p.y];
        }
        return retour;
    }

    /**
     * Étape 8 : Place les unités initiales dans les coins du plateau selon le nombre de joueurs
     * Pour 2 joueurs : coins opposés (0,0) et (SIZE_X-1, SIZE_Y-1)
     * Pour 3 joueurs : 3 coins (0,0), (SIZE_X-1, 0), (0, SIZE_Y-1)
     * Pour 4 joueurs : 4 coins (0,0), (SIZE_X-1, 0), (0, SIZE_Y-1), (SIZE_X-1, SIZE_Y-1)
     * Par défaut : 8 unités par joueur
     */
    public void placerUnitesInitiales(int nombreJoueurs, Joueur j1, Joueur j2, Joueur j3, Joueur j4) {
        int nombreUnitesParJoueur = 8;  // Nombre d'unités par joueur au départ

        System.out.println("\n=== PLACEMENT DES UNITÉS INITIALES (Étape 8) ===");

        // Joueur 1 : Coin supérieur gauche (0, 0)
        int coinJ1_x = 0;
        int coinJ1_y = 0;
        Case caseJ1 = grilleCases[coinJ1_x][coinJ1_y];
        for (int i = 0; i < nombreUnitesParJoueur; i++) {
            Elfes unite = new Elfes(this);
            unite.setProprietaire(j1);
            unite.allerSurCase(caseJ1);
        }
        System.out.println("Joueur 1 (" + j1.getPeuple() + ") - Case (" + coinJ1_x + "," + coinJ1_y + "): " +
                caseJ1.getNombreUnites() + " unités");

        // Joueur 2 : Coin inférieur droit (SIZE_X-1, SIZE_Y-1) pour 2 joueurs
        //            Coin supérieur droit (SIZE_X-1, 0) pour 3-4 joueurs
        int coinJ2_x, coinJ2_y;
        if (nombreJoueurs == 2) {
            coinJ2_x = SIZE_X - 1;
            coinJ2_y = SIZE_Y - 1;
        } else {
            coinJ2_x = SIZE_X - 1;
            coinJ2_y = 0;
        }
        Case caseJ2 = grilleCases[coinJ2_x][coinJ2_y];
        for (int i = 0; i < nombreUnitesParJoueur; i++) {
            Elfes unite = new Elfes(this);
            unite.setProprietaire(j2);
            unite.allerSurCase(caseJ2);
        }
        System.out.println("Joueur 2 (" + j2.getPeuple() + ") - Case (" + coinJ2_x + "," + coinJ2_y + "): " +
                caseJ2.getNombreUnites() + " unités");

        // Joueur 3 : Coin inférieur gauche (0, SIZE_Y-1) - seulement si 3+ joueurs
        if (nombreJoueurs >= 3 && j3 != null) {
            int coinJ3_x = 0;
            int coinJ3_y = SIZE_Y - 1;
            Case caseJ3 = grilleCases[coinJ3_x][coinJ3_y];
            for (int i = 0; i < nombreUnitesParJoueur; i++) {
                Elfes unite = new Elfes(this);
                unite.setProprietaire(j3);
                unite.allerSurCase(caseJ3);
            }
            System.out.println("Joueur 3 (" + j3.getPeuple() + ") - Case (" + coinJ3_x + "," + coinJ3_y + "): " +
                    caseJ3.getNombreUnites() + " unités");
        }

        // Joueur 4 : Coin inférieur droit (SIZE_X-1, SIZE_Y-1) - seulement si 4 joueurs
        if (nombreJoueurs >= 4 && j4 != null) {
            int coinJ4_x = SIZE_X - 1;
            int coinJ4_y = SIZE_Y - 1;
            Case caseJ4 = grilleCases[coinJ4_x][coinJ4_y];
            for (int i = 0; i < nombreUnitesParJoueur; i++) {
                Elfes unite = new Elfes(this);
                unite.setProprietaire(j4);
                unite.allerSurCase(caseJ4);
            }
            System.out.println("Joueur 4 (" + j4.getPeuple() + ") - Case (" + coinJ4_x + "," + coinJ4_y + "): " +
                    caseJ4.getNombreUnites() + " unités");
        }

        System.out.println("==========================================\n");

        setChanged();
        notifyObservers();
    }

    // Méthode de compatibilité pour 2 joueurs (ancienne signature)
    public void placerUnitesInitiales(Joueur j1, Joueur j2) {
        placerUnitesInitiales(2, j1, j2, null, null);
    }

}
