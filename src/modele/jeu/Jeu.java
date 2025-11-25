package modele.jeu;

import modele.plateau.Plateau;
import modele.plateau.Case;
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
        // Étape 5 : Valider le coup avant de l'appliquer
        if (validerCoup(coup)) {
            // Obtenir la référence de l'unité sur la case de départ
            Unites uniteRef = coup.dep.getUnites();

            if (uniteRef == null || coup.dep.getNombreUnites() == 0) {
                System.out.println("Erreur : Aucune unité disponible sur cette case");
                return;
            }

            // Vérifier si l'unité référencée peut être déplacée (elle n'est pas jouée)
            boolean peutDeplacerUniteRef = !uniteRef.isDejaJoueeCeTour();

            // Vérifier si la case d'arrivée a déjà une unité du même propriétaire
            Unites uniteArrivee = coup.arr.getUnites();
            boolean memeProprietaire = (uniteArrivee != null &&
                    uniteArrivee.getProprietaire() == uniteRef.getProprietaire());

            if (peutDeplacerUniteRef) {
                // L'unité référencée n'est pas jouée : on la déplace physiquement
                // Incrémenter le compteur d'unités déplacées AVANT de déplacer l'unité
                coup.dep.incrementerUnitesDeplacees();

                if (memeProprietaire) {
                    // La case d'arrivée a déjà une unité du même propriétaire : juste incrémenter le compteur
                    coup.arr.incrementerUnites();
                    // L'unité réelle quitte sa case (quitterCase() décrémente automatiquement)
                    uniteRef.quitterCase();
                } else {
                    // La case d'arrivée est vide ou a une unité d'un autre propriétaire
                    // Déplacer l'unité réelle normalement (allerSurCase() gère les compteurs)
                    uniteRef.allerSurCase(coup.arr);
                }
                uniteRef.setDejaJoueeCeTour(true);
            }
            // Sinon, l'unité référencée est déjà jouée mais il reste d'autres unités
            // On simule le déplacement en manipulant uniquement les compteurs
            else {
                // Décrémenter le compteur de la case de départ (une unité part)
                coup.dep.decrementerUnites();
                // Incrémenter le compteur d'unités déplacées depuis cette case
                coup.dep.incrementerUnitesDeplacees();

                if (memeProprietaire) {
                    // La case d'arrivée a déjà une unité du même propriétaire : juste incrémenter le compteur
                    coup.arr.incrementerUnites();
                } else {
                    // La case d'arrivée est vide : créer une nouvelle unité réelle
                    // (seulement si la case est vraiment vide, sinon on incrémente juste le compteur)
                    if (uniteArrivee == null) {
                        Unites nouvelleUnite = new Elfes(plateau);
                        nouvelleUnite.setProprietaire(uniteRef.getProprietaire());
                        nouvelleUnite.setMouvement(uniteRef.getMouvement());
                        nouvelleUnite.setDejaJoueeCeTour(true);  // Marquer comme jouée
                        nouvelleUnite.allerSurCase(coup.arr);
                    } else {
                        // La case d'arrivée a une unité d'un autre propriétaire : on ne peut pas la déplacer ici
                        // (normalement, validerCoup() devrait avoir rejeté ce cas)
                        System.out.println("Erreur : Case d'arrivée occupée par un autre propriétaire");
                        // Annuler la décrémentation et le compteur
                        coup.dep.incrementerUnites();
                        coup.dep.decrementerUnitesDeplacees();
                        return;
                    }
                }
            }

            // IMPORTANT : On ne crée PAS une nouvelle unité non jouée pour la référence
            // car cela permettrait de la déplacer à nouveau dans le même tour
            // La référence reste vers l'unité originale (qui est jouée), et on utilise
            // le compteur unitesDeplaceesCeTour pour savoir combien d'unités ont été déplacées

            // Notifier le plateau des changements
            plateau.notifierChangement();
        } else {
            System.out.println("Coup invalide !");
        }
    }

    // Étape 5 : Validation des coups

    /**
     * Valide un coup selon les règles du jeu
     * @param coup Le coup à valider
     * @return true si le coup est valide, false sinon
     */
    public boolean validerCoup(Coup coup) {
        if (coup == null || coup.dep == null || coup.arr == null) {
            return false;
        }

        // 1. Vérifier que la case de départ contient une unité du joueur actif
        if (!plateau.contientUniteDuJoueur(coup.dep, joueurActif)) {
            System.out.println("Erreur : La case de départ ne contient pas d'unité du joueur actif");
            return false;
        }

        // 2. Vérifier qu'il y a au moins une unité non jouée sur la case
        if (!coup.dep.peutDeplacerUnite()) {
            System.out.println("Erreur : Aucune unité non jouée disponible sur cette case");
            return false;
        }

        // Utiliser l'unité référencée pour les vérifications suivantes
        Unites unite = coup.dep.getUnites();
        if (unite == null) {
            return false;
        }

        // 2b. IMPORTANT : Vérifier que l'unité référencée n'a pas déjà été jouée ce tour
        // Si l'unité référencée est jouée, on ne peut la déplacer que si c'est une unité virtuelle
        // (c'est-à-dire qu'il reste d'autres unités non jouées sur la case)
        if (unite.isDejaJoueeCeTour()) {
            // L'unité référencée est jouée, vérifier s'il reste des unités non déplacées
            int unitesNonDeplacees = coup.dep.getNombreUnites() - coup.dep.getUnitesDeplaceesCeTour();
            if (unitesNonDeplacees <= 0) {
                System.out.println("Erreur : Toutes les unités de cette case ont déjà été déplacées ce tour");
                return false;
            }
        }

        // 2c. IMPORTANT : Vérifier aussi si on essaie de déplacer vers une case qui contient une unité déjà jouée
        // Si la case d'arrivée a une unité du même joueur qui est déjà jouée, on ne peut pas la déplacer
        Unites uniteArrivee = coup.arr.getUnites();
        if (uniteArrivee != null && uniteArrivee.getProprietaire() == joueurActif && uniteArrivee.isDejaJoueeCeTour()) {
            System.out.println("Erreur : La case d'arrivée contient une unité qui a déjà été déplacée ce tour");
            return false;
        }

        // 3. Vérifier que le déplacement est vers une case adjacente
        if (!plateau.sontAdjacentes(coup.dep, coup.arr)) {
            System.out.println("Erreur : Le déplacement doit être vers une case adjacente");
            return false;
        }

        // 4. Vérifier que la case d'arrivée peut être occupée
        // (pas d'unité du même joueur)
        if (!plateau.peutEtreOccupee(coup.arr, joueurActif)) {
            System.out.println("Erreur : La case d'arrivée contient déjà une unité du même joueur");
            return false;
        }

        // 5. Vérifier que la distance ne dépasse pas la portée de mouvement
        int distance = plateau.distanceEntreCases(coup.dep, coup.arr);
        if (distance > unite.getMouvement()) {
            System.out.println("Erreur : La distance dépasse la portée de mouvement de l'unité");
            return false;
        }

        return true;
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

    // Étape 5 : Méthodes pour obtenir les cases accessibles

    /**
     * Retourne les cases accessibles depuis une case donnée pour le joueur actif
     * @param caseDepart La case de départ
     * @return Liste des cases accessibles
     */
    public java.util.List<modele.plateau.Case> getCasesAccessibles(modele.plateau.Case caseDepart) {
        if (caseDepart == null || !plateau.contientUniteDuJoueur(caseDepart, joueurActif)) {
            return new java.util.ArrayList<>();
        }

        // Étape 5 : Vérifier qu'on peut déplacer une unité de cette case
        if (!caseDepart.peutDeplacerUnite()) {
            return new java.util.ArrayList<>();
        }

        // Utiliser l'unité référencée pour calculer les cases accessibles
        Unites uniteRef = caseDepart.getUnites();
        if (uniteRef == null) {
            return new java.util.ArrayList<>();
        }

        // Utiliser l'unité référencée pour calculer les cases accessibles
        // (toutes les unités du même type ont la même portée de mouvement)
        return plateau.getCasesAccessibles(caseDepart, uniteRef);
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

        // Étape 5 : Réinitialiser le statut "déjà jouée" de toutes les unités
        reinitialiserUnitesJouees();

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

    // Étape 5 : Réinitialiser le statut des unités jouées

    /**
     * Réinitialise le statut "déjà jouée" de toutes les unités du plateau
     */
    private void reinitialiserUnitesJouees() {
        Case[][] cases = plateau.getCases();
        for (int x = 0; x < cases.length; x++) {
            for (int y = 0; y < cases[x].length; y++) {
                Case c = cases[x][y];
                if (c != null && c.getUnites() != null) {
                    c.getUnites().reinitialiserTour();
                }
                // Étape 5 : Réinitialiser aussi le compteur d'unités déplacées pour cette case
                if (c != null) {
                    c.reinitialiserUnitesDeplacees();
                }
            }
        }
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
