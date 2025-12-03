/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele.plateau;

import modele.jeu.Unites;
import modele.jeu.Joueur;
import java.util.ArrayList;
import java.util.List;

public class Case {

    protected List<Unites> unites;  // Liste des unités sur cette case
    protected Plateau plateau;
    protected Biome biome;

    public Case(Plateau _plateau, Biome _biome) {
        plateau = _plateau;
        biome = _biome;
        unites = new ArrayList<>();  // Initialiser la liste vide
    }

    public void quitterLaCase(Unites unite) {
        // Retirer l'unité de la liste
        unites.remove(unite);
    }

    public void ajouterUnite(Unites unite) {
        // Ajouter l'unité à la liste
        if (!unites.contains(unite)) {
            unites.add(unite);
        }
    }

    // Getter pour le nombre d'unités (lecture frontend)
    public int getNombreUnites() {
        return unites.size();
    }

    // Getter pour obtenir la première unité (pour compatibilité avec l'ancien code)
    public Unites getUnites() {
        if (unites.isEmpty()) {
            return null;
        }
        return unites.get(0);
    }

    // Obtenir toutes les unités sur cette case
    public List<Unites> getToutesLesUnites() {
        return new ArrayList<>(unites);  // Retourner une copie pour éviter les modifications externes
    }

    // Étape 5 : Vérifier si on peut déplacer une unité de cette case
    // Retourne true si au moins une unité n'a pas été déplacée ce tour
    public boolean peutDeplacerUnite() {
        if (unites.isEmpty()) {
            return false;
        }

        // Vérifier s'il existe au moins une unité non jouée
        for (Unites unite : unites) {
            if (!unite.isDejaJoueeCeTour()) {
                return true;
            }
        }

        return false;
    }

    // Étape 5 : Obtenir une unité non jouée (pour le déplacement)
    public Unites getUniteNonJouee() {
        for (Unites unite : unites) {
            if (!unite.isDejaJoueeCeTour()) {
                return unite;
            }
        }
        return null;  // Toutes les unités ont été jouées
    }

    // Étape 5 : Obtenir le nombre d'unités non jouées sur cette case
    public int getNombreUnitesNonJouees() {
        int count = 0;
        for (Unites unite : unites) {
            if (!unite.isDejaJoueeCeTour()) {
                count++;
            }
        }
        return count;
    }

    // Étape 5 : Vérifier si la case contient une unité du joueur spécifié
    public boolean contientUniteDuJoueur(Joueur joueur) {
        for (Unites unite : unites) {
            if (unite.getProprietaire() == joueur) {
                return true;
            }
        }
        return false;
    }

    // Étape 5 : Obtenir une unité du joueur spécifié (pour vérifier le propriétaire)
    public Unites getUniteDuJoueur(Joueur joueur) {
        for (Unites unite : unites) {
            if (unite.getProprietaire() == joueur) {
                return unite;
            }
        }
        return null;
    }

    public Biome getBiome() {
        return biome;
    }
}
