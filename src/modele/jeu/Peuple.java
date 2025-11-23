package modele.jeu;

import modele.plateau.Biome;

/**
 * Énumération représentant les différents peuples disponibles dans le jeu
 */
public enum Peuple {
    HUMAIN,
    ELFE,
    NAIN,
    GOBELIN;

    /**
     * Retourne le terrain favori du peuple
     * @return Le biome favori de ce peuple
     */
    public Biome getTerrainFavori() {
        switch (this) {
            case HUMAIN:
                return Biome.PLAINE;
            case ELFE:
                return Biome.FORET;
            case NAIN:
                return Biome.MONTAGNE;
            case GOBELIN:
                return Biome.DESERT;
            default:
                return null;
        }
    }
}

