package modele.jeu;

import modele.plateau.Case;
import modele.plateau.Plateau;

/**
 * Entités amenées à bouger
 */
public abstract class Unites {

    protected Case c;
    protected Plateau plateau;
    protected Joueur proprietaire;

    public Unites(Plateau _plateau) {
        plateau = _plateau;

    }

    public void quitterCase() {
        if (c != null) {
            c.quitterLaCase();
            c = null;
        }
    }
    public void allerSurCase(Case _c) {
        if (c != null) {
            quitterCase();

        }
        c = _c;
        plateau.arriverCase(c, this);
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
