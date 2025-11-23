package modele.jeu;
import modele.plateau.Biome;
public class Joueur {
    private Jeu jeu;
    private Peuple peuple;

    //public Joueur(Jeu _jeu) {
      //  jeu = _jeu;
   // }
    public Joueur(Jeu _jeu, Peuple _peuple) {
        jeu = _jeu;
        peuple = _peuple;
    }

    public Peuple getPeuple() {
        return peuple;
    }

    public Biome getTerrainFavori() {
        return peuple.getTerrainFavori();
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
