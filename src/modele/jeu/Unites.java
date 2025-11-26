package modele.jeu;

import modele.plateau.Case;
import modele.plateau.Plateau;

/**
 * Entités amenées à bouger
 */
public class Unites {

    protected Case c;
    protected Plateau plateau;
    protected Joueur proprietaire;
    protected int mouvement;  // Étape 5 : Caractéristique de mouvement (nombre de cases)
    protected boolean dejaJoueeCeTour;  // Étape 5 : Indique si l'unité a déjà été jouée ce tour

    public Unites(Plateau _plateau) {
        plateau = _plateau;
        mouvement = 1;  // Par défaut, une unité peut se déplacer d'1 case
        dejaJoueeCeTour = false;  // Au début, aucune unité n'a été jouée
    }

    // Étape 5 : Getters et setters pour le mouvement
    public int getMouvement() {
        return mouvement;
    }

    public void setMouvement(int mouvement) {
        this.mouvement = mouvement;
    }

    // Étape 5 : Getters et setters pour le suivi des unités jouées
    public boolean isDejaJoueeCeTour() {
        return dejaJoueeCeTour;
    }

    public void setDejaJoueeCeTour(boolean dejaJoueeCeTour) {
        this.dejaJoueeCeTour = dejaJoueeCeTour;
    }

    // Étape 5 : Réinitialiser le statut "déjà jouée" (appelé à la fin du tour)
    public void reinitialiserTour() {
        dejaJoueeCeTour = false;
    }

    public void allerSurCase(Case _c) {
        if (c != null) {
        }
        if(c != null) {
            c = _c;
            plateau.arriverCase(c, this);
        }else{
            Unites u = new Unites(plateau);
            u.proprietaire = proprietaire;
            u.dejaJoueeCeTour = true;
            plateau.arriverCase(_c, u);
        }
    }

    // Étape 5 : Assigner une case sans incrémenter le compteur (pour les références)
    // Utilisé uniquement pour mettre à jour la référence d'une case sans créer de nouvelle unité
    public void assignerCaseSansIncrementer(Case _c) {
        c = _c;
    }

    public Case getCase() {
        return c;
    }

    public Joueur getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Joueur proprietaire) {
        this.proprietaire = proprietaire;
    }





}
