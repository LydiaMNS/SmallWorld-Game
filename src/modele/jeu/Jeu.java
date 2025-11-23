package modele.jeu;

import modele.plateau.Plateau;

public class Jeu extends Thread{
    private Plateau plateau;
    private Joueur j1;
    private Joueur j2;
    protected Coup coupRecu;



    public Jeu() {
        plateau = new Plateau();
        plateau.initialiser();

       // j1 = new Joueur(this);
       // j2 = new Joueur(this);
        j1 = new Joueur(this, Peuple.HUMAIN);
        j2 = new Joueur(this, Peuple.ELFE);
        // Afficher les informations des joueurs dans la console just pour tester
        System.out.println("=== INFORMATIONS DES JOUEURS ===");
        System.out.println("Joueur 1: " + j1.getPeuple() + " (Terrain favori: " + j1.getTerrainFavori() + ")");
        System.out.println("Joueur 2: " + j2.getPeuple() + " (Terrain favori: " + j2.getTerrainFavori() + ")");
        System.out.println("================================");
        plateau.placerUnitesInitiales(j1, j2);

        start();

    }

    public Plateau getPlateau() {
        return plateau;
    }

    public void envoyerCoup(Coup c) {
        coupRecu = c;

        synchronized (this) {
            notify();
        }

    }


    public void appliquerCoup(Coup coup) {
        plateau.deplacerUnite(coup.dep, coup.arr);
    }

    public void run() {
        jouerPartie();
    }

    public void jouerPartie() {

        while(true) {
            Coup c = j1.getCoup();
            appliquerCoup(c);

        }

    }


}
