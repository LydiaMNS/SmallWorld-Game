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

    public static final int SIZE_X = 8;
    public static final int SIZE_Y = 8;


    private HashMap<Case, Point> map = new  HashMap<Case, Point>(); // permet de récupérer la position d'une case à partir de sa référence
    private Case[][] grilleCases = new Case[SIZE_X][SIZE_Y]; // permet de récupérer une case à partir de ses coordonnées
    private Random random = new Random();

    public Plateau() {
        initPlateauVide();
    }

    public Case[][] getCases() {
        return grilleCases;
    }

    private void initPlateauVide() {
        // Distribution équitable des biomes
        // Pour un plateau 8x8 = 64 cases, il faut 16 cases de chaque type (64/4 = 16)
        int nombreTotalCases = SIZE_X * SIZE_Y;
        int nombreBiomes = Biome.values().length;
        int nombreCasesParBiome = nombreTotalCases / nombreBiomes;

        // Créer une liste avec le bon nombre de chaque biome
        List<Biome> listeBiomes = new ArrayList<Biome>();
        for (Biome biome : Biome.values()) {
            for (int i = 0; i < nombreCasesParBiome; i++) {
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


        Elfes c = new Elfes(this);
        c.allerSurCase(grilleCases[4][7]);

        setChanged();
        notifyObservers();

    }

    public void arriverCase(Case c, Unites u) {
        c.ajouterUnite(u);
    }

    // Étape 5 : Méthode publique pour notifier les changements (car setChanged() est protected)
    public void notifierChangement() {
        setChanged();
        notifyObservers();
    }

    public void deplacerUnite(Case c1, Case c2) {
        if (c1.u != null && c1.getNombreUnites() > 0) {
            c1.u.allerSurCase(c2);
            setChanged();
            notifyObservers();
        }
    }

    // Étape 5 : Méthodes de validation des déplacements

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

        // Vérifier si les cases sont adjacentes (différence de 1 en x OU en y, mais pas les deux)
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

        Unites u = c.getUnites();
        return u != null && u.getProprietaire() == joueur;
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

        // Si la case est vide, elle peut être occupée
        if (c.getNombreUnites() == 0) {
            return true;
        }

        // Si la case contient une unité d'un autre joueur, elle peut être occupée (attaque)
        Unites u = c.getUnites();
        if (u != null && u.getProprietaire() != joueur) {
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
            return Integer.MAX_VALUE;  // Distance infinie si les cases n'existent pas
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
     * Place quelques unités dans les coins pour tester l'étape 3 (empilement)
     * ⚠️ C'EST UN TEST - Peut être supprimé plus tard
     */
    public void placerUnitesInitiales(Joueur j1, Joueur j2) {
        // Coin supérieur gauche (Joueur 1) - Case (0,0)
        Elfes unite1_j1 = new Elfes(this);
        unite1_j1.setProprietaire(j1);
        unite1_j1.allerSurCase(grilleCases[0][0]);

        Elfes unite2_j1 = new Elfes(this);
        unite2_j1.setProprietaire(j1);
        unite2_j1.allerSurCase(grilleCases[0][0]);  // Empilement

        Elfes unite3_j1 = new Elfes(this);
        unite3_j1.setProprietaire(j1);
        unite3_j1.allerSurCase(grilleCases[0][0]);  // Empilement

        // Coin inférieur droit (Joueur 2) - Case (7,7)
        Elfes unite1_j2 = new Elfes(this);
        unite1_j2.setProprietaire(j2);
        unite1_j2.allerSurCase(grilleCases[7][7]);

        Elfes unite2_j2 = new Elfes(this);
        unite2_j2.setProprietaire(j2);
        unite2_j2.allerSurCase(grilleCases[7][7]);  // Empilement

        // Afficher dans la console pour vérifier
        System.out.println("\n=== PLACEMENT DES UNITÉS (Test Étape 3) ===");
        System.out.println("Case (0,0) - Joueur 1: " + grilleCases[0][0].getNombreUnites() + " unités");
        System.out.println("Case (7,7) - Joueur 2: " + grilleCases[7][7].getNombreUnites() + " unités");
        System.out.println("==========================================\n");

        setChanged();
        notifyObservers();
    }

}
