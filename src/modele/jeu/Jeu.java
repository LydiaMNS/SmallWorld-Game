package modele.jeu;

import modele.plateau.Plateau;
import modele.plateau.Case;
import modele.plateau.Biome;
import java.util.Observable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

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
    private Joueur j3;
    private Joueur j4;
    private int nombreJoueurs;
    protected Coup coupRecu;

    // Gestion des tours
    private Joueur joueurActif;  // Le joueur qui doit jouer actuellement
    private int numeroTour;      // Numéro du tour actuel (1, 2, 3, ...)
    private int toursMaximum;    // Nombre maximum de tours par joueur (par défaut 6)
    private boolean tourEnCours; // Indique si un tour est en cours



    //
    public Jeu(int nombreJoueurs) {
        this.nombreJoueurs = nombreJoueurs;

        // Déterminer la taille du plateau selon le nombre de joueurs
        // 2 joueurs = 6x6, 3 joueurs = 7x7, 4 joueurs = 8x8
        int taillePlateau;
        if (nombreJoueurs == 2) {
            taillePlateau = 6;
        } else if (nombreJoueurs == 3) {
            taillePlateau = 7;
        } else {  // 4 joueurs
            taillePlateau = 8;
        }

        plateau = new Plateau(taillePlateau, taillePlateau);
        plateau.initialiser();

        // Attribution aléatoire des peuples aux joueurs
        // Créer une liste avec tous les peuples disponibles
        List<Peuple> peuplesDisponibles = new ArrayList<>();
        peuplesDisponibles.add(Peuple.HUMAIN);
        peuplesDisponibles.add(Peuple.ELFE);
        peuplesDisponibles.add(Peuple.NAIN);
        peuplesDisponibles.add(Peuple.GOBELIN);

        // Mélanger aléatoirement la liste
        Collections.shuffle(peuplesDisponibles, new Random());

        // Assigner un peuple aléatoire à chaque joueur
        j1 = new Joueur(this, peuplesDisponibles.get(0));  // J 1 = Peuple aléatoire
        j2 = new Joueur(this, peuplesDisponibles.get(1));  // J 2 = Peuple aléatoire

        if (nombreJoueurs >= 3) {
            j3 = new Joueur(this, peuplesDisponibles.get(2));  // J 3 = Peuple aléatoire
        }

        if (nombreJoueurs >= 4) {
            j4 = new Joueur(this, peuplesDisponibles.get(3));  // J 4 = Peuple aléatoire
        }

        // Initialisation du système de tours
        joueurActif = j1;
        numeroTour = 1;
        toursMaximum = 6;      // 6 tours par défaut
        tourEnCours = false;   // Aucun tour en cours au début

        // Afficher les informations des joueurs dans la console ca just test ,je le supprime apres
        System.out.println("=== INFORMATIONS DES JOUEURS ===");
        System.out.println("Joueur 1: " + j1.getPeuple() + " (Terrain favori: " + j1.getTerrainFavori() + ")");
        System.out.println("Joueur 2: " + j2.getPeuple() + " (Terrain favori: " + j2.getTerrainFavori() + ")");
        if (nombreJoueurs >= 3) {
            System.out.println("Joueur 3: " + j3.getPeuple() + " (Terrain favori: " + j3.getTerrainFavori() + ")");
        }
        if (nombreJoueurs >= 4) {
            System.out.println("Joueur 4: " + j4.getPeuple() + " (Terrain favori: " + j4.getTerrainFavori() + ")");
        }
        System.out.println("================================");

        //  Placer les unités dans les coins selon le nombre de joueurs
        plateau.placerUnitesInitiales(nombreJoueurs, j1, j2, j3, j4);

        start();
    }


    public Jeu() {
        this(2);  // Appeler le constructeur avec 2 joueurs par défaut
    }

    public Plateau getPlateau() {
        return plateau;
    }

    //  Getters pour les joueurs (nécessaires pour l'affichage)
    public Joueur getJoueur1() {
        return j1;
    }

    public Joueur getJoueur2() {
        return j2;
    }

    //
    public Joueur getJoueur3() {
        return j3;
    }

    public Joueur getJoueur4() {
        return j4;
    }

    public void envoyerCoup(Coup c) {
        coupRecu = c;

        synchronized (this) {
            notify();
        }

    }

    public void appliquerDeplacement(Case caseDepart, Case caseArrivee) {
        if (caseDepart == null || caseArrivee == null) {
            return;
        }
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

            uniteADeplacer.quitterCase();  // Retirer de la case de départ
            uniteADeplacer.allerSurCase(caseArrivee);  // Ajouter à la case d'arrivée
        } else {
            // La case d'arrivée est vide, on déplace normalement
            uniteADeplacer.allerSurCase(caseArrivee);
        }

        //
        // Elle pourra encore attaquer après le déplacement, mais ne pourra plus se déplacer
        uniteADeplacer.setDejaDeplaceeCeTour(true);


        plateau.notifierChangement();
    }

    //  Appliquer une attaque (depuis la position actuelle de l'unité)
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

        // Vérifier que c'est bien une case ennemie
        if (caseAttaquee.getNombreUnites() == 0 ||
                caseAttaquee.contientUniteDuJoueur(uniteAttaquante.getProprietaire())) {
            System.out.println("Erreur : Cette case ne contient pas d'unitee ennemie");
            return;
        }

        // Resoudre l'attaque
        resoudreAttaque(caseAttaquante, caseAttaquee, uniteAttaquante);
        uniteAttaquante.setDejaJoueeCeTour(true);
        plateau.notifierChangement();
    }

    public void appliquerCoup(Coup coup) {
        //  Valider le coup avant de l'appliquer
        if (validerCoup(coup)) {
            // Obtenir une unité non jouée de la case de départ
            Unites uniteADeplacer = coup.dep.getUniteNonJouee();

            if (uniteADeplacer == null) {
                System.out.println("Erreur : Aucune unité non jouée disponible sur cette case");
                return;
            }

            Unites uniteArrivee = coup.arr.getUniteDuJoueur(uniteADeplacer.getProprietaire());
            boolean memeProprietaire = (uniteArrivee != null);
            //  Vérifier si on attaque une case ennemie
            boolean caseEnnemie = (coup.arr.getNombreUnites() > 0 && !memeProprietaire);
            if (caseEnnemie) {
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
            plateau.notifierChangement();
        } else {
            System.out.println("Coup invalide !");
        }
    }

    //  Résoudre une attaque entre deux cases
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

        // Résoudre le combat de manière aleatoire mais influencee par les forces
        boolean attaquantGagne = resoudreCombat(forceAttaquant, forceDefenseur);

        if (attaquantGagne) {
            // L'attaquant gagne : on élimine l'unité défenseuse nrmlm c comme ca
            System.out.println("Attaque réussie ! L'unité ennemie est éliminée.");
            eliminerUnite(uniteDefenseuse, caseAttaquee);

            // L'unite attaquante se deplace sur la case attaquee Slm si elle n'a pas déjà été déplacee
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

            // Ajouter des points au joueur attaquant
            uniteAttaquante.getProprietaire().ajouterPoints(1);
            System.out.println("Joueur " + uniteAttaquante.getProprietaire().getPeuple() +
                    " gagne 1 point ! Score: " + uniteAttaquante.getProprietaire().getScore());
        } else {
            // Le defenseur gagne : lunité attaquante est éliminee
            System.out.println("Attaque échouée ! L'unité attaquante est éliminée.");
            eliminerUnite(uniteAttaquante, caseAttaquante);

            // Ajouter des points au joueur défenseur
            uniteDefenseuse.getProprietaire().ajouterPoints(1);
            System.out.println("Joueur " + uniteDefenseuse.getProprietaire().getPeuple() +
                    " gagne 1 point ! Score: " + uniteDefenseuse.getProprietaire().getScore());
        }
    }
    // Prend en compte le terrain, le peuple, et le nombre d'unités sur la case
    private int calculerForceCombat(Unites unite, Case c) {
        int force = 1;
        Biome biomeCase = c.getBiome();
        Biome terrainFavori = unite.getProprietaire().getTerrainFavori();
        if (biomeCase == terrainFavori) {
            force += 1;  // Bonus de +1 si on est sur son terrain favori
        }


        int nombreUnites = c.getNombreUnites();
        if (nombreUnites > 1) {
            force += (nombreUnites - 1);  // +1 par unité supplémentaire
        }

        return force;
    }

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

    // Éliminer une unité (la retirer de la case et du jeu)
    private void eliminerUnite(Unites unite, Case c) {
        unite.quitterCase();

        System.out.println("Unité éliminée de la case.");
    }

    //Validation des coups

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
            if (!coup.dep.peutDeplacerUnite() && coup.dep.getUniteNonJouee() == null) {
                System.out.println("Erreur : Aucune unité disponible pour attaquer sur cette case");
                return false;
            }
        } else {
            // C'est un déplacement : vérifier qu'il y a une unité non déplacée
            if (!coup.dep.peutDeplacerUnite()) {
                System.out.println("Erreur : Aucune unité non déplacée disponible sur cette case");
                return false;
            }
        }

        Unites unite = caseEnnemie ? coup.dep.getUniteNonJouee() : coup.dep.getUniteNonDeplacee();
        if (unite == null) {
            return false;
        }

        //  Vérifier que le déplacement est vers une case adjacente
        if (!plateau.sontAdjacentes(coup.dep, coup.arr)) {
            System.out.println("Erreur : Le déplacement doit être vers une case adjacente");
            return false;
        }

        if (!caseEnnemie && !plateau.peutEtreOccupee(coup.arr, joueurActif)) {
            System.out.println("Erreur : La case d'arrivée contient déjà une unité du même joueur");
            return false;
        }

        // Si c'est une attaque, on doit vérifier que c'est adjacent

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

    // Méthodes pour gérer lObservable des tours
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

        // Determiner le gagnant
        Joueur gagnant = determinerGagnant();
        System.out.println("\n🏆 GAGNANT : Joueur " + gagnant.getPeuple() + " avec " + gagnant.getScore() + " points !");

        // Notifier les observateurs que la partie est terminee
        notifierChangementTour();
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

        return plateau.getCasesAccessibles(caseDepart, unite);
    }

    //  Obtenir les cases qu'on peut attaquer depuis une case donnée
    public java.util.List<Case> getCasesAttaquables(Case caseDepart) {
        if (caseDepart == null || !plateau.contientUniteDuJoueur(caseDepart, joueurActif)) {
            return new java.util.ArrayList<>();
        }
        return plateau.getCasesAttaquables(caseDepart, joueurActif);
    }

    /**
     * Vérifie si la partie est terminée
     * La partie se termine quand tous les joueurs ont joué le nombre maximum de tours
     */
    public boolean estPartieTerminee() {
        // Calcul : si on a dépassé le nombre de tours maximum pour tous les joueurs
        // Pour 2 joueurs, 6 tours chacun = 12 tours au total
        int toursTotaux = (numeroTour - 1) * nombreJoueurs;
        return toursTotaux >= toursMaximum * nombreJoueurs;
    }

    /**
     * Termine le tour du joueur actif et passe au joueur suivant
     */
    public void terminerTour() {
        tourEnCours = false;
        reinitialiserUnitesJouees();
        // etap7: Calculer les points du joueur actif basés sur le terrain favori
        calculerPointsTerrainFavori(joueurActif);
        // Étape 8 : Passer au joueur suivant selon le nombre de joueurs
        if (joueurActif == j1) {
            joueurActif = j2;
        } else if (joueurActif == j2) {
            if (nombreJoueurs >= 3) {
                joueurActif = j3;
            } else {
                joueurActif = j1;
                numeroTour++;
            }
        } else if (joueurActif == j3) {
            if (nombreJoueurs >= 4) {
                joueurActif = j4;
            } else {
                joueurActif = j1;
                numeroTour++;
            }
        } else if (joueurActif == j4) {
            joueurActif = j1;
            numeroTour++;
        }

        notifierChangementTour();

        System.out.println("Tour terminé. Prochain joueur : " + joueurActif.getPeuple());

        // Verifier si la partie est terminee apres ce tour
        if (estPartieTerminee()) {
            System.out.println("\n=== PARTIE TERMINÉE ===");
            afficherScoresFinaux();
            Joueur gagnant = determinerGagnant();
            System.out.println("\n🏆 GAGNANT : Joueur " + gagnant.getPeuple() + " avec " + gagnant.getScore() + " points !");
            notifierChangementTour();
        }
    }


    /**
     * Réinitialise le statut "déjà jouée" de toutes les unités du plateau
     */
    private void reinitialiserUnitesJouees() {
        Case[][] cases = plateau.getCases();
        for (int x = 0; x < cases.length; x++) {
            for (int y = 0; y < cases[x].length; y++) {
                Case c = cases[x][y];
                if (c != null) {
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
            coupRecu = null;
            synchronized (this) {
                notify();
            }
        }
    }

    /**
     * Étape 7 : Calcule les points du joueur basés sur le contrôle de son terrain favori
     * À la fin de son tour, le joueur gagne 1 point pour chaque case de son terrain favori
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
        if (nombreJoueurs >= 3 && j3 != null) {
            System.out.println("Joueur 3 (" + j3.getPeuple() + "): " + j3.getScore() + " points");
        }
        if (nombreJoueurs >= 4 && j4 != null) {
            System.out.println("Joueur 4 (" + j4.getPeuple() + "): " + j4.getScore() + " points");
        }
    }

    // Determine le joueur gagnant celui avec le score le plus eleve
    public Joueur determinerGagnant() {
        Joueur gagnant = j1;
        int scoreMax = j1.getScore();

        if (j2.getScore() > scoreMax) {
            gagnant = j2;
            scoreMax = j2.getScore();
        }

        if (nombreJoueurs >= 3 && j3 != null && j3.getScore() > scoreMax) {
            gagnant = j3;
            scoreMax = j3.getScore();
        }

        if (nombreJoueurs >= 4 && j4 != null && j4.getScore() > scoreMax) {
            gagnant = j4;
            scoreMax = j4.getScore();
        }

        return gagnant;
    }

    public boolean estPartieTermineeMaintenant() {
        return estPartieTerminee();
    }


}

