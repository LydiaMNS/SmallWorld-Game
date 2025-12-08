import vuecontroleur.VueControleur;
import vuecontroleur.FenetreChoixJoueurs;
import modele.jeu.Jeu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("TEST CONSOLE - Si vous voyez ce message,");
        System.out.println("la console fonctionne correctement !");
        System.out.println("========================================");

        System.out.println("\n=== DÉMARRAGE DU PROGRAMME ===");
        System.out.println("Le programme SmallWorld démarre...");

        Runnable r = new Runnable() {
            @Override
            public void run() {
                JFrame fenetreTemp = new JFrame();
                fenetreTemp.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                FenetreChoixJoueurs fenetreChoix = new FenetreChoixJoueurs(fenetreTemp);
                int nombreJoueurs = fenetreChoix.afficherEtObtenirNombreJoueurs();

                fenetreTemp.dispose();
// les If c'etais just pr les teste dans la console (system.out)
                if (nombreJoueurs > 0) {
                    System.out.println("Nombre de joueurs choisi : " + nombreJoueurs);
                    System.out.println("Lancement de la partie...");
                    System.out.println("Création de la fenêtre graphique...");

                    VueControleur vc = new VueControleur(new Jeu(nombreJoueurs));
                    vc.setVisible(true);

                    System.out.println("Fenêtre graphique créée et affichée.");
                } else {
                    System.out.println("Partie annulée.");
                    System.exit(0);
                }
            }
        };

        SwingUtilities.invokeLater(r);
    }
}
