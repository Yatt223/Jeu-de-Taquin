package src.model;


/**
 * Les quatre directions de déplacement possibles.
 * La direction indique le sens de déplacement de la case VIDE.
 *
 * Exemple : Direction.HAUT signifie que la case vide monte,
 * ce qui revient à dire que la tuile du dessus descend.
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public enum Direction {

    HAUT(-1, 0),
    BAS(1, 0),
    GAUCHE(0, -1),
    DROITE(0, 1);

    /** Décalage en ligne (delta row) */
    private final int dl;
    /** Décalage en colonne (delta col) */
    private final int dc;

    Direction(int dl, int dc) {
        this.dl = dl;
        this.dc = dc;
    }

    public int getDl() { return dl; }
    public int getDc() { return dc; }

    /**
     * Retourne la direction opposée.
     * Utile pour le solveur (dérouler les étapes en sens inverse).
     */
    public Direction opposee() {
        switch (this) {
            case HAUT:   return BAS;
            case BAS:    return HAUT;
            case GAUCHE: return DROITE;
            case DROITE: return GAUCHE;
            default: throw new IllegalStateException();
        }
    }
}