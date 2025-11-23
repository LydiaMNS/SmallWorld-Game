/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele.plateau;
import modele.jeu.Unites;


public class Case {

    // TODO : ajouter le biome de la case
     protected Unites u;
    protected Plateau plateau;
    protected Biome biome;
    protected int nombreUnites;



    public void quitterLaCase() {

       // u = null;
        decrementerUnites();
        if (nombreUnites == 0) {
            u = null;  // Plus d'unité si le compteur arrive à 0
        }
    }


/*
    public Case(Plateau _plateau) {

        plateau = _plateau;
    }
    */
public Case(Plateau _plateau, Biome _biome) {
    plateau = _plateau;
    biome = _biome;
    nombreUnites = 0;
}
    public void ajouterUnite(Unites unite) {
        incrementerUnites();
        u = unite;
    }
    public void incrementerUnites() {
        nombreUnites++;
    }
    public void decrementerUnites() {
        if (nombreUnites > 0) {
            nombreUnites--;
        }
    }



    public Unites getUnites() {
        return u;
    }
    public int getNombreUnites() {
        return nombreUnites;
    }
    public Biome getBiome() {
        return biome;
    }

   }
/////////////////////////////////

