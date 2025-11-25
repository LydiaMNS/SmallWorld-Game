/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele.plateau;

import modele.jeu.Unites;

public class Case {

    protected Unites u;  // Référence à une unité (pour l'affichage)
    protected int nombreUnites;  // Compteur d'unités sur la case
    protected int unitesDeplaceesCeTour;  // Étape 5 : Nombre d'unités déplacées depuis cette case dans le tour actuel
    protected Plateau plateau;
    protected Biome biome;

    public Case(Plateau _plateau, Biome _biome) {
        plateau = _plateau;
        biome = _biome;
        nombreUnites = 0;  // Initialisation à 0
        unitesDeplaceesCeTour = 0;  // Étape 5 : Aucune unité déplacée au début
    }

    public void quitterLaCase() {
        decrementerUnites();
        if (nombreUnites == 0) {
            u = null;  // Plus d'unité si le compteur arrive à 0
        } else {
            // Étape 5 : Si l'unité qui part était la référence et qu'il reste des unités,
            // on doit mettre à jour la référence. Mais comme on ne stocke qu'une référence,
            // on ne peut pas savoir quelle unité reste. On laisse la référence telle quelle
            // et on comptera sur le fait que le système créera une nouvelle référence
            // quand une autre unité arrivera sur la case.
        }
    }

    public void ajouterUnite(Unites unite) {
        incrementerUnites();
        u = unite;  // Garde une référence pour l'affichage
    }

    // Méthodes de gestion du nombre d'unités (backend)
    public void incrementerUnites() {
        nombreUnites++;
    }

    public void decrementerUnites() {
        if (nombreUnites > 0) {
            nombreUnites--;
        }
    }

    // Getter pour le nombre d'unités (lecture frontend)
    public int getNombreUnites() {
        return nombreUnites;
    }

    public Unites getUnites() {
        return u;
    }

    // Étape 5 : Vérifier si on peut déplacer une unité de cette case
    // Retourne true si au moins une unité n'a pas été déplacée ce tour
    public boolean peutDeplacerUnite() {
        if (u == null || nombreUnites == 0) {
            return false;
        }

        // Si l'unité référencée n'est pas jouée, on peut la déplacer
        if (!u.isDejaJoueeCeTour()) {
            return true;
        }

        // Si l'unité référencée est jouée, vérifier s'il reste des unités non déplacées
        // Le nombre d'unités non déplacées = nombreUnites - unitesDeplaceesCeTour
        // IMPORTANT : Si l'unité référencée est jouée ET qu'il n'y a qu'une seule unité sur la case,
        // on ne peut pas la déplacer (car c'est la même unité qui est jouée)
        if (nombreUnites == 1) {
            return false;  // Une seule unité jouée = on ne peut pas la déplacer
        }

        return (nombreUnites - unitesDeplaceesCeTour) > 0;
    }

    // Étape 5 : Incrémenter le compteur d'unités déplacées (appelé quand on déplace une unité)
    public void incrementerUnitesDeplacees() {
        unitesDeplaceesCeTour++;
    }

    // Étape 5 : Décrémenter le compteur d'unités déplacées (pour annuler en cas d'erreur)
    public void decrementerUnitesDeplacees() {
        if (unitesDeplaceesCeTour > 0) {
            unitesDeplaceesCeTour--;
        }
    }

    // Étape 5 : Réinitialiser le compteur d'unités déplacées (appelé à la fin du tour)
    public void reinitialiserUnitesDeplacees() {
        unitesDeplaceesCeTour = 0;
    }

    // Étape 5 : Getter pour le nombre d'unités déplacées ce tour
    public int getUnitesDeplaceesCeTour() {
        return unitesDeplaceesCeTour;
    }

    // Étape 5 : Obtenir le nombre d'unités non jouées sur cette case
    public int getNombreUnitesNonJouees() {
        if (u == null || nombreUnites == 0) {
            return 0;
        }

        // Si l'unité référencée n'est pas jouée, toutes les unités peuvent être déplacées
        if (!u.isDejaJoueeCeTour()) {
            return nombreUnites;
        }

        // Si l'unité référencée est jouée, seules les autres unités (nombreUnites - 1) peuvent être déplacées
        // Mais comme on ne peut pas distinguer les unités individuelles, on retourne nombreUnites
        // (la logique dans Jeu.java gérera cela)
        return nombreUnites;
    }

    public Biome getBiome() {
        return biome;
    }

    // Étape 5 : Méthode pour mettre à jour la référence d'unité
    // (nécessaire quand on déplace une unité et qu'il en reste d'autres)
    public void setUniteReference(Unites nouvelleReference) {
        u = nouvelleReference;
    }


}
