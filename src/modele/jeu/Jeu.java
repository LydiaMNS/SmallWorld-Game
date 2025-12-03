package modele.jeu;

import modele.plateau.Plateau;
import modele.plateau.Case;
import modele.plateau.Biome;
import java.util.Observable;

public class Jeu extends Thread{
    //  Observable interne pour notifier les changements de tour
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

    //  Gestion des tours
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

        //  Initialisation du système de tours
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

        start();  // Démarrer le thread

    }

    public Plateau getPlateau() {
        return plateau;
    }

    //  Getters pour les joueurs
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


    //  Appliquer un déplacement (sans marquer comme jouée, pour permettre attaque après)
    public void appliquerDeplacement(Case caseDepart, Case caseArrivee) {
        if (caseDepart == null || caseArrivee == null) {
            return;
        }

        // Obtenir une unité non déplacée de la case de départ
        Unites uniteADeplacer = caseDepart.getUniteNonDeplacee();

        if (uniteADeplacer == null) {
            System.out.println("Erreur : Aucune unité non déplacée disponible sur cette case");
            return;
        }

        // Vérifier que c'est un déplacement valide (pas une attaque)
        if (caseArrivee.getNombreUnites() > 0 &&
                !caseArrivee.contientUniteDuJoueur(uniteADeplacer.getProprietaire())) {
            System.out.println("Erreur : Utilisez appliquerAttaque() pour attaquer");
            return;
        }

        // Vérifier si la case d'arrivée a déjà une unité du même propriétaire
        Unites uniteArrivee = caseArrivee.getUniteDuJoueur(uniteADeplacer.getProprietaire());
        boolean memeProprietaire = (uniteArrivee != null);

        if (memeProprietaire) {
            // La case d'arrivée a déjà une unité du même propriétaire :
            // On déplace l'unité vers cette case (elle sera ajoutée à la liste)
            uniteADeplacer.quitterCase();  // Retirer de la case de départ
            uniteADeplacer.allerSurCase(caseArrivee);  // Ajouter à la case d'arrivée
        } else {
            // La case d'arrivée est vide, on déplace normalement
            uniteADeplacer.allerSurCase(caseArrivee);
        }

        //  Marquer l'unité comme déplacée (mais pas comme jouée)

        uniteADeplacer.setDejaDeplaceeCeTour(true);


        plateau.notifierChangement();
    }


    public void appliquerAttaque(Case caseAttaquante, Case caseAttaquee) {
        if (caseAttaquante == null || caseAttaquee == null) {
            return;
        }

        // Obtenir une unité non jouée de la case attaquante
        Unites uniteAttaquante = caseAttaquante.getUniteNonJouee();

        if (uniteAttaquante == null) {
            System.out.println("Erreur : Aucune unité non jouée disponible sur cette case");
            return;
        }


        if (caseAttaquee.getNombreUnites() == 0 ||
                caseAttaquee.contientUniteDuJoueur(uniteAttaquante.getProprietaire())) {
            System.out.println("Erreur : Cette case ne contient pas d'unité ennemie");
            return;
        }


        resoudreAttaque(caseAttaquante, caseAttaquee, uniteAttaquante);

        // Marquer l'unité comme jouée ce tour (après l'attaque, elle ne peut plus rien faire)
        uniteAttaquante.setDejaJoueeCeTour(true);

        // Notifier le plateau des changements
        plateau.notifierChangement();
    }


    public void appliquerCoup(Coup coup) {
        //: Valider le coup avant de l'appliquer
        if (validerCoup(coup)) {

            Unites uniteADeplacer = coup.dep.getUniteNonJouee();

            if (uniteADeplacer == null) {
                System.out.println("Erreur : Aucune unité non jouée disponible sur cette case");
                return;
            }

            // Vérifier si la case d'arrivée a déjà une unité du même propriétaire
            Unites uniteArrivee = coup.arr.getUniteDuJoueur(uniteADeplacer.getProprietaire());
            boolean memeProprietaire = (uniteArrivee != null);

            //  Vérifier si on attaque une case ennemie
            boolean caseEnnemie = (coup.arr.getNombreUnites() > 0 && !memeProprietaire);

            if (caseEnnemie) {
                // C'est une attaque ! On résout le combat
                resoudreAttaque(coup.dep, coup.arr, uniteADeplacer);
                // Marquer comme jouée après l'attaque
                uniteADeplacer.setDejaJoueeCeTour(true);
            } else if (memeProprietaire) {
                // La case d'arrivée a déjà une unité du même propriétaire :
                // On déplace l'unité vers cette case (elle sera ajoutée à la liste)
                uniteADeplacer.quitterCase();  // Retirer de la case de départ
                uniteADeplacer.allerSurCase(coup.arr);  // Ajouter à la case d'arrivée
                // Marquer comme jouée après le déplacement
                uniteADeplacer.setDejaJoueeCeTour(true);
            } else {
                // La case d'arrivée est vide, on déplace normalement
                uniteADeplacer.allerSurCase(coup.arr);
                // Marquer comme jouée après le déplacement
                uniteADeplacer.setDejaJoueeCeTour(true);
            }

            // Notifier le plateau des changements
            plateau.notifierChangement();
        } else {
            System.out.println("Coup invalide !");
        }
    }

    // Résoudre une attaque entre deux cases

    private void resoudreAttaque(Case caseAttaquante, Case caseAttaquee, Unites uniteAttaquante) {

        Unites uniteDefenseuse = null;
        for (Unites u : caseAttaquee.getToutesLesUnites()) {
            if (u.getProprietaire() != uniteAttaquante.getProprietaire()) {
                uniteDefenseuse = u;
                break;  // On prend la première unité ennemie
            }
        }

        if (uniteDefenseuse == null) {
            System.out.println("Erreur : Pas d'unité ennemie trouvée sur la case attaquée");
            return;
        }

        // Calculer les forces de combat
        int forceAttaquant = calculerForceCombat(uniteAttaquante, caseAttaquante);
        int forceDefenseur = calculerForceCombat(uniteDefenseuse, caseAttaquee);

        // Résoudre le combat de manière aléatoire
        boolean attaquantGagne = resoudreCombat(forceAttaquant, forceDefenseur);

        if (attaquantGagne) {
            // L'attaquant gagne : on élimine l'unité défenseuse
            System.out.println("Attaque réussie ! L'unité ennemie est éliminée.");
            eliminerUnite(uniteDefenseuse, caseAttaquee);

            // L'unité attaquante se déplace sur la case attaquée SEULEMENT si elle n'a pas déjà été déplacée
            // Si elle a déjà été déplacée, elle reste sur sa case actuelle
            if (!uniteAttaquante.isDejaDeplaceeCeTour()) {
                // L'unité n'a pas encore été déplacée, elle peut se déplacer sur la case attaquée
                uniteAttaquante.quitterCase();
                uniteAttaquante.allerSurCase(caseAttaquee);
                System.out.println("Unité attaquante se déplace sur la case attaquée.");
            } else {
                // L'unité a déjà été déplacée, elle reste sur sa case actuelle
                System.out.println("Unité attaquante reste sur sa case (déjà déplacée ce tour).");
            }

            // Ajouter des points au joueur attaquant (1 point par unité éliminée)
            uniteAttaquante.getProprietaire().ajouterPoints(1);
            System.out.println("Joueur " + uniteAttaquante.getProprietaire().getPeuple() +
                    " gagne 1 point ! Score: " + uniteAttaquante.getProprietaire().getScore());
        } else {
            // Le défenseur gagne : l'unité attaquante est éliminée
            System.out.println("Attaque échouée ! L'unité attaquante est éliminée.");
            eliminerUnite(uniteAttaquante, caseAttaquante);

            // Ajouter des points au joueur défenseur (1 point par unité éliminée)
            uniteDefenseuse.getProprietaire().ajouterPoints(1);
            System.out.println("Joueur " + uniteDefenseuse.getProprietaire().getPeuple() +
                    " gagne 1 point ! Score: " + uniteDefenseuse.getProprietaire().getScore());
        }
    }

    //  Calculer la force de combat d'une unité
    // Prend en compte le terrain, le peuple, et le nombre d'unités sur la case
    private int calculerForceCombat(Unites unite, Case c) {
        int force = 1;  // Force de base

        // Modificateur selon le terrain favori du joueur
        Biome biomeCase = c.getBiome();
        Biome terrainFavori = unite.getProprietaire().getTerrainFavori();
        if (biomeCase == terrainFavori) {
            force += 1;  // Bonus de +1 si on est sur son terrain favori
        }

        // Modificateur selon le nombre d'unités sur la case (plus on est nombreux, plus on est fort)
        int nombreUnites = c.getNombreUnites();
        if (nombreUnites > 1) {
            force += (nombreUnites - 1);  // +1 par unité supplémentaire
        }

        return force;
    }

    //  Résoudre le combat de manière aléatoire mais influencée par les forces
    // Plus la force est élevée, plus on a de chances de gagner
    private boolean resoudreCombat(int forceAttaquant, int forceDefenseur) {
        // On génère un nombre aléatoire entre 0 et (forceAttaquant + forceDefenseur)
        int totalForce = forceAttaquant + forceDefenseur;
        if (totalForce == 0) {
            totalForce = 1;  // Éviter division par zéro
        }

        int random = (int)(Math.random() * totalForce);

        // Si le random est inférieur à la force de l'attaquant, il gagne
        return random < forceAttaquant;
    }

    // Étape 6 : Éliminer une unité (la retirer de la case et du jeu)
    private void eliminerUnite(Unites unite, Case c) {
        // Retirer l'unité de la case (quitterLaCase fait déjà le travail)
        unite.quitterCase();

        System.out.println("Unité éliminée de la case.");
    }

    //  Validation des coups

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

        // 2. Vérifier qu'il y a au moins une unité non déplacée sur la case (pour déplacement)
        // Si c'est une attaque, on vérifie différemment
        boolean caseEnnemie = (coup.arr.getNombreUnites() > 0 &&
                !coup.arr.contientUniteDuJoueur(joueurActif));

        if (caseEnnemie) {
            // C'est une attaque : vérifier qu'i
            if (!coup.dep.peutDeplacerUnite() && coup.dep.getUniteNonJouee() == null) {
                System.out.println("Erreur : Aucune unité disponible pour attaquer sur cette case");
                return false;
            }
        } else {

            if (!coup.dep.peutDeplacerUnite()) {
                System.out.println("Erreur : Aucune unité non déplacée disponible sur cette case");
                return false;
            }
        }

        //
        Unites unite = caseEnnemie ? coup.dep.getUniteNonJouee() : coup.dep.getUniteNonDeplacee();
        if (unite == null) {
            return false;
        }

        // 4. Vérifier que le déplacement est vers une case adjacente
        if (!plateau.sontAdjacentes(coup.dep, coup.arr)) {
            System.out.println("Erreur : Le déplacement doit être vers une case adjacente");
            return false;
        }

        // 5. Vérifier que la case d'arrivée peut être occupée
        // (pas d'unité du même joueur, sauf si c'est une attaque)


        if (!caseEnnemie && !plateau.peutEtreOccupee(coup.arr, joueurActif)) {
            System.out.println("Erreur : La case d'arrivée contient déjà une unité du même joueur");
            return false;
        }

        // Si c'est une attaque, on doit vérifier que c'est adjacent (déjà fait plus haut)

        // 6. Vérifier que la distance ne dépasse pas la portée de mouvement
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

    //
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
        //  Boucle de jeu avec gestion des tours
        while (!estPartieTerminee()) {
            // Début du tour du joueur actif
            tourEnCours = true;
            //  Initialiser le nombre d'unités au début du tour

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

    //  Méthodes de gestion des tours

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

    //  Méthodes pour obtenir les cases accessibles

    /**
     * Retourne les cases accessibles depuis une case donnée pour le joueur actif
     * @param caseDepart La case de départ
     * @return Liste des cases accessibles
     */
    public java.util.List<modele.plateau.Case> getCasesAccessibles(modele.plateau.Case caseDepart) {
        if (caseDepart == null || !plateau.contientUniteDuJoueur(caseDepart, joueurActif)) {
            return new java.util.ArrayList<>();
        }

        //  Vérifier qu'on peut déplacer une unité de cette case
        if (!caseDepart.peutDeplacerUnite()) {
            return new java.util.ArrayList<>();
        }

        // Obtenir une unité non jouée pour calculer les cases accessibles
        Unites unite = caseDepart.getUniteNonJouee();
        if (unite == null) {
            return new java.util.ArrayList<>();
        }

        // Utiliser cette unité pour calculer les cases accessibles
        // (toutes les unités du même type ont la même portée de mouvement)
        return plateau.getCasesAccessibles(caseDepart, unite);
    }

    //  Obtenir les cases qu'on peut attaquer depuis une case donnée
    public java.util.List<Case> getCasesAttaquables(Case caseDepart) {
        if (caseDepart == null || !plateau.contientUniteDuJoueur(caseDepart, joueurActif)) {
            return new java.util.ArrayList<>();
        }

        // Retourner les cases attaquables depuis cette case
        return plateau.getCasesAttaquables(caseDepart, joueurActif);
    }

    /**
     * Vérifie si la partie est terminée
     * La partie se termine quand tous les joueurs ont joué le nombre maximum de tours
     */
    public boolean estPartieTerminee() {
        // Calcul : si on a dépassé le nombre de tours maximum pour tous les joueurs

        int toursTotaux = (numeroTour - 1) * 2; // Chaque tour compte pour 2 joueurs
        return toursTotaux >= toursMaximum * 2;
    }

    /**
     * Termine le tour du joueur actif et passe au joueur suivant
     */
    public void terminerTour() {
        tourEnCours = false;

        //  Réinitialiser le statut "déjà jouée" de toutes les unités
        reinitialiserUnitesJouees();

        // Calculer les points du joueur actif (étape 7 - à implémenter plus tard)
        calculerPointsTerrainFavori(joueurActif);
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

    // Réinitialiser le statut des unités jouées

    /**
     * Réinitialise le statut "déjà jouée" de toutes les unités du plateau
     */
    private void reinitialiserUnitesJouees() {
        Case[][] cases = plateau.getCases();
        for (int x = 0; x < cases.length; x++) {
            for (int y = 0; y < cases[x].length; y++) {
                Case c = cases[x][y];
                if (c != null) {
                    // Réinitialiser toutes les unités de cette case
                    for (Unites unite : c.getToutesLesUnites()) {
                        unite.reinitialiserTour();
                    }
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
    //calcule de point
    /**
*  Calcule les points du joueur basés sur le controle de son terrain favori
     * z la fin de son tour, le joueur gagne 1 point pour chaque case de son terrain favori
     * occupée par au moins une de ses unités
     * @param joueur Le joueur pour lequel calculer les points
     */
    private void calculerPointsTerrainFavori(Joueur joueur) {
        if (joueur == null) {
            return;
        }

        Biome terrainFavori = joueur.getTerrainFavori();
        int pointsGagnes = 0;

        // Parcourir toutes les cases du plateau
        Case[][] cases = plateau.getCases();
        for (int x = 0; x < cases.length; x++) {
            for (int y = 0; y < cases[x].length; y++) {
                Case c = cases[x][y];
                if (c == null) {
                    continue;
                }

                // Vérifier si la case est du terrain favori du joueur
                if (c.getBiome() == terrainFavori) {
                    // Vérifier si le joueur a au moins une unité sur cette case
                    if (c.contientUniteDuJoueur(joueur)) {
                        pointsGagnes++;
                    }
                }
            }
        }

        // Ajouter les points au joueur
        if (pointsGagnes > 0) {
            joueur.ajouterPoints(pointsGagnes);
            System.out.println("Joueur " + joueur.getPeuple() + " gagne " + pointsGagnes +
                    " point(s) pour le contrôle de son terrain favori (" + terrainFavori + "). " +
                    "Score total: " + joueur.getScore());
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
