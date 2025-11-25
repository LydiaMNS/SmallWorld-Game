package modele.jeu;

import modele.plateau.Plateau;
import java.util.Observable;

public class Jeu extends Thread{
    // Étape 4 : Observable interne pour notifier les changements de tour
    private ObservableTour observableTour = new ObservableTour();

    // Classe interne pour gérer les notifications de tour
    private static class ObservableTour extends Observable {
        @Override
        public synchronized void setChanged() {
            super.setChanged();
        }
    }
    private Plateau plateau;
    private Joueur j1;
    private Joueur j2;
    protected Coup coupRecu;

    // Étape 4 : Gestion des tours
    private Joueur joueurActif;  // Le joueur qui doit jouer actuellement
    private int numeroTour;      // Numéro du tour actuel (1, 2, 3, ...)
    private int toursMaximum;    // Nombre maximum de tours par joueur (par défaut 6)
    private boolean tourEnCours; // Indique si un tour est en cours



    public Jeu() {
        plateau = new Plateau();
        plateau.initialiser();

        // Assigner un peuple à chaque joueur
        j1 = new Joueur(this, Peuple.HUMAIN);  // Joueur 1 = Humain (terrain favori : Plaine)
        j2 = new Joueur(this, Peuple.ELFE);   // Joueur 2 = Elfe (terrain favori : Forêt)

        // Étape 4 : Initialisation du système de tours
        joueurActif = j1;      // Le premier joueur commence
        numeroTour = 1;        // On commence au tour 1
        toursMaximum = 6;      // 6 tours par défaut
        tourEnCours = false;   // Aucun tour en cours au début

        // Afficher les informations des joueurs dans la console
        System.out.println("=== INFORMATIONS DES JOUEURS ===");
        System.out.println("Joueur 1: " + j1.getPeuple() + " (Terrain favori: " + j1.getTerrainFavori() + ")");
        System.out.println("Joueur 2: " + j2.getPeuple() + " (Terrain favori: " + j2.getTerrainFavori() + ")");
        System.out.println("================================");

        // Placer quelques unités dans les coins pour tester l'étape 3
        plateau.placerUnitesInitiales(j1, j2);

        start();  // Démarrer le thread (hérite de Thread)

    }

    public Plateau getPlateau() {
        return plateau;
    }

    // Étape 4 : Getters pour les joueurs (nécessaires pour l'affichage)
    public Joueur getJoueur1() {
        return j1;
    }

    public Joueur getJoueur2() {
        return j2;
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

    @Override
    public void run() {
        jouerPartie();
    }

    // Étape 4 : Méthodes pour gérer l'Observable des tours
    public void addTourObserver(java.util.Observer o) {
        observableTour.addObserver(o);
    }

    public void removeTourObserver(java.util.Observer o) {
        observableTour.deleteObserver(o);
    }

    private void notifierChangementTour() {
        observableTour.setChanged();
        observableTour.notifyObservers();
    }

    public void jouerPartie() {
        // Étape 4 : Boucle de jeu avec gestion des tours
        while (!estPartieTerminee()) {
            // Début du tour du joueur actif
            tourEnCours = true;
            System.out.println("\n=== TOUR " + numeroTour + " - " + getJoueurActif().getPeuple() + " ===");

            // Le joueur actif peut jouer plusieurs coups pendant son tour
            boolean tourTermine = false;
            while (tourEnCours && !tourTermine) {
                Coup c = joueurActif.getCoup();
                if (c != null) {
                    appliquerCoup(c);
                } else {
                    tourTermine = true;
                }
            }

            // Fin du tour : passer au joueur suivant
            terminerTour();
        }

        // La partie est terminée
        System.out.println("\n=== PARTIE TERMINÉE ===");
        afficherScoresFinaux();
    }

    // Étape 4 : Méthodes de gestion des tours

    /**
     * Retourne le joueur qui doit jouer actuellement
     */
    public Joueur getJoueurActif() {
        return joueurActif;
    }

    /**
     * Retourne le numéro du tour actuel
     */
    public int getNumeroTour() {
        return numeroTour;
    }

    /**
     * Retourne le nombre maximum de tours
     */
    public int getToursMaximum() {
        return toursMaximum;
    }

    /**
     * Vérifie si la partie est terminée
     * La partie se termine quand tous les joueurs ont joué le nombre maximum de tours
     */
    public boolean estPartieTerminee() {
        // Calcul : si on a dépassé le nombre de tours maximum pour tous les joueurs
        // Pour 2 joueurs, 6 tours chacun = 12 tours au total
        int toursTotaux = (numeroTour - 1) * 2; // Chaque tour compte pour 2 joueurs
        return toursTotaux >= toursMaximum * 2;
    }

    /**
     * Termine le tour du joueur actif et passe au joueur suivant
     */
    public void terminerTour() {
        tourEnCours = false;

        // Calculer les points du joueur actif (étape 7 - à implémenter plus tard)
        // calculerPointsTerrainFavori(joueurActif);

        // Passer au joueur suivant
        if (joueurActif == j1) {
            joueurActif = j2;
        } else {
            joueurActif = j1;
            numeroTour++; // Nouveau tour quand on revient au joueur 1
        }

        // Notifier les observateurs pour mettre à jour l'affichage
        notifierChangementTour();

        System.out.println("Tour terminé. Prochain joueur : " + joueurActif.getPeuple());
    }

    /**
     * Permet au joueur de terminer son tour manuellement
     * Cette méthode peut être appelée depuis l'interface utilisateur
     */
    public void terminerTourManuellement() {
        if (tourEnCours) {
            // Réveiller le thread qui attend dans getCoup() en envoyant null
            coupRecu = null;  // Signal pour terminer le tour
            synchronized (this) {
                notify();  // Réveiller le thread en attente
            }
        }
    }

    /**
     * Affiche les scores finaux de tous les joueurs
     * (À compléter avec le système de points des étapes suivantes)
     */
    private void afficherScoresFinaux() {
        System.out.println("Scores finaux :");
        System.out.println("Joueur 1 (" + j1.getPeuple() + "): " + j1.getScore() + " points");
        System.out.println("Joueur 2 (" + j2.getPeuple() + "): " + j2.getScore() + " points");
    }


}
