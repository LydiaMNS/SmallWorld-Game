package vuecontroleur;

import modele.jeu.Jeu;
import modele.jeu.Joueur;
import modele.plateau.Biome;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Petite fenêtre pour choisir combien y a de joueurs au début
public class FenetreChoixJoueurs extends JDialog {

    private int nombreJoueursChoisi = 2;   // par défaut on met 2
    private boolean partieLancee = false;  // pour savoir si on a cliqué sur lancer
    private Jeu jeuTemporaire = null;      // juste pour afficher infos joueurs

    private JPanel panelInfosJoueurs;
    private JButton boutonLancer;

    public FenetreChoixJoueurs(JFrame parent) {
        super(parent, "Configuration de la Partie", true);

        setLayout(new BorderLayout());
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel labelInstruction = new JLabel("Combien de joueurs ?");
        labelInstruction.setFont(new Font("Arial", Font.BOLD, 18));
        labelInstruction.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelPrincipal.add(labelInstruction);

        panelPrincipal.add(Box.createVerticalStrut(20));

        JPanel panelBoutons = new JPanel();
        panelBoutons.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // Bouton 2 joueurs
        JButton bouton2J = new JButton("2 Joueurs");
        bouton2J.setPreferredSize(new Dimension(120, 50));
        bouton2J.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nombreJoueursChoisi = 2;
                afficherInfosJoueurs();
            }
        });
        panelBoutons.add(bouton2J);

        // Bouton 3 joueurs
        JButton bouton3J = new JButton("3 Joueurs");
        bouton3J.setPreferredSize(new Dimension(120, 50));
        bouton3J.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nombreJoueursChoisi = 3;
                afficherInfosJoueurs();
            }
        });
        panelBoutons.add(bouton3J);

        // Bouton 4 joueurs
        JButton bouton4J = new JButton("4 Joueurs");
        bouton4J.setPreferredSize(new Dimension(120, 50));
        bouton4J.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nombreJoueursChoisi = 4;
                afficherInfosJoueurs();
            }
        });
        panelBoutons.add(bouton4J);

        panelPrincipal.add(panelBoutons);
        panelPrincipal.add(Box.createVerticalStrut(20));

        // Ici on affiche les infos des joueurs après le choix
        panelInfosJoueurs = new JPanel();
        panelInfosJoueurs.setLayout(new BoxLayout(panelInfosJoueurs, BoxLayout.Y_AXIS));
        panelInfosJoueurs.setBorder(BorderFactory.createTitledBorder("Infos Joueurs"));
        panelInfosJoueurs.setVisible(false);
        panelPrincipal.add(panelInfosJoueurs);

        panelPrincipal.add(Box.createVerticalStrut(20));

        // Bouton pour lancer la partie
        boutonLancer = new JButton("Lancer la Partie");
        boutonLancer.setPreferredSize(new Dimension(200, 50));
        boutonLancer.setFont(new Font("Arial", Font.BOLD, 16));
        boutonLancer.setEnabled(false);
        boutonLancer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                partieLancee = true;
                dispose();
            }
        });
        boutonLancer.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelPrincipal.add(boutonLancer);

        add(panelPrincipal, BorderLayout.CENTER);
    }

    // Montre les infos des joueurs selon combien on a choisi
    private void afficherInfosJoueurs() {

        jeuTemporaire = new Jeu(nombreJoueursChoisi);

        panelInfosJoueurs.removeAll();

        JLabel labelTitre = new JLabel("Configuration de la partie :");
        labelTitre.setFont(new Font("Arial", Font.BOLD, 14));
        labelTitre.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelInfosJoueurs.add(labelTitre);
        panelInfosJoueurs.add(Box.createVerticalStrut(10));

        ajouterInfoJoueur(panelInfosJoueurs, 1, jeuTemporaire.getJoueur1());
        ajouterInfoJoueur(panelInfosJoueurs, 2, jeuTemporaire.getJoueur2());

        if (nombreJoueursChoisi >= 3) {
            ajouterInfoJoueur(panelInfosJoueurs, 3, jeuTemporaire.getJoueur3());
        }
        if (nombreJoueursChoisi >= 4) {
            ajouterInfoJoueur(panelInfosJoueurs, 4, jeuTemporaire.getJoueur4());
        }

        panelInfosJoueurs.setVisible(true);
        boutonLancer.setEnabled(true);

        revalidate();
        repaint();
    }

    // Ajoute juste un petit label avec infos du joueur
    private void ajouterInfoJoueur(JPanel panel, int numero, Joueur joueur) {
        if (joueur == null) return;

        String peuple = joueur.getPeuple().toString();
        Biome terrainFavori = joueur.getTerrainFavori();

        String texte = "Joueur " + numero + " : " + peuple + " (Terrain : " + terrainFavori + ")";
        JLabel labelJoueur = new JLabel(texte);

        switch (numero) {
            case 1: labelJoueur.setForeground(Color.BLUE); break;
            case 2: labelJoueur.setForeground(Color.RED); break;
            case 3: labelJoueur.setForeground(Color.GREEN); break;
            case 4: labelJoueur.setForeground(new Color(255, 200, 0)); break;
        }

        labelJoueur.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(labelJoueur);
        panel.add(Box.createVerticalStrut(5));
    }

    // Ouvre la fenêtre et renvoie combien il y a de joueurs
    public int afficherEtObtenirNombreJoueurs() {
        setVisible(true);

        if (partieLancee)
            return nombreJoueursChoisi;

        return -1;
    }
}
