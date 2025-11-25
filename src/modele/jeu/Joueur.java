package modele.jeu;

import modele.plateau.Biome;

public class Joueur {
    private Jeu jeu;
    private Peuple peuple;
    private int score;  // Étape 4 : Score du joueur

    public Joueur(Jeu _jeu, Peuple _peuple) {
        jeu = _jeu;
        peuple = _peuple;
        score = 0;  // Score initialisé à 0
    }

    public Peuple getPeuple() {
        return peuple;
    }

    public Biome getTerrainFavori() {
        return peuple.getTerrainFavori();
    }

    // Étape 4 : Getters et setters pour le score
    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void ajouterPoints(int points) {
        this.score += points;
    }

    public Coup getCoup() {

        synchronized (jeu) {
            try {
                jeu.wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        return jeu.coupRecu;
    }
}
