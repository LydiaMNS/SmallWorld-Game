/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele.plateau;

import modele.jeu.Unites;

import java.util.Stack;

public class Case {

    protected Stack<Unites> u;  // Référence à une unité (pour l'affichage)
    protected Plateau plateau;
    protected Biome biome;

    public Case(Plateau _plateau, Biome _biome) {
        plateau = _plateau;
        biome = _biome;
        u = new Stack<>();
    }

    public void ajouterUnite(Unites unite) {
        u.add(unite);  // Garde une référence pour l'affichage
    }

    public Stack<Unites> getUnites() {
        return u;
    }

    // Étape 5 : Vérifier si on peut déplacer une unité de cette case
    // Retourne true si au moins une unité n'a pas été déplacée ce tour
    public boolean peutDeplacerUnite() {
        if (u.isEmpty()) {
            return false;
        }

        // Si l'unité référencée n'est pas jouée, on peut la déplacer
        Unites _u = u.peek();
        if (!_u.isDejaJoueeCeTour()) {
            return true;
        }

        return true;
    }

    // Étape 5 : Obtenir le nombre d'unités non jouées sur cette case
    public int getNombreUnitesNonJouees() {
        if (u.empty()) {
            return 0;
        }
        int nonJouees = 0;
        for (Unites _u : u) {
            if (!_u.isDejaJoueeCeTour()) {
                nonJouees++;
            }
        }

        return nonJouees;
    }

    public Biome getBiome() {
        return biome;
    }
}
