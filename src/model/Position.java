package src.model;


/**
 * Représente une coordonnée (ligne, colonne) dans la grille du Taquin.
 * Classe immuable : une Position créée ne peut pas être modifiée.
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public class Position {

    private final int ligne;
    private final int colonne;

    public Position(int ligne, int colonne) {
        this.ligne = ligne;
        this.colonne = colonne;
    }

    public int getLigne() {
        return ligne;
    }

    public int getColonne() {
        return colonne;
    }

    /**
     * Vérifie si cette position est adjacente à une autre
     * (distance de Manhattan == 1).
     */
    public boolean estAdjacente(Position autre) {
        int dl = Math.abs(this.ligne - autre.ligne);
        int dc = Math.abs(this.colonne - autre.colonne);
        return (dl + dc) == 1;
    }

    /**
     * Distance de Manhattan entre deux positions.
     * Utilisée par l'heuristique du solveur A*.
     */
    public int distanceManhattan(Position autre) {
        return Math.abs(this.ligne - autre.ligne) + Math.abs(this.colonne - autre.colonne);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position other = (Position) o;
        return this.ligne == other.ligne && this.colonne == other.colonne;
    }

    @Override
    public int hashCode() {
        return 31 * ligne + colonne;
    }

    @Override
    public String toString() {
        return "(" + ligne + ", " + colonne + ")";
    }
}