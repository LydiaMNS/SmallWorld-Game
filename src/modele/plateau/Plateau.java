/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele.plateau;


import modele.jeu.Elfes;
import modele.jeu.Unites;
import modele.jeu.Joueur;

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

    public void deplacerUnite(Case c1, Case c2) {
        if (c1.u != null && c1.getNombreUnites() > 0) {
            c1.u.allerSurCase(c2);
            setChanged();
            notifyObservers();
        }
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
    /// //////////////////ici just pour le test a changer apres le bon positionnement des unité//////////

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
    /// //////////////////////////////
}


/// ////////////////////////////
