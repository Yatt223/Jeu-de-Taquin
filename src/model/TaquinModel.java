package src.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import src.observer.IObservable;
import src.observer.IObservateur;

/**
 * ============================================================
 * MODÈLE principal du jeu de Taquin — couche M du MVC.
 * ============================================================
 *
 * Responsabilités :
 * - Maintenir l'état de la grille (tableau 2D d'entiers).
 * - Appliquer et valider les déplacements.
 * - Générer une configuration aléatoire résolvable.
 * - Détecter l'état de victoire.
 * - Notifier les observateurs (vues) à chaque changement d'état.
 *
 * Convention : la case vide est représentée par la valeur 0.
 * La grille finale attendue est :
 * 1 2 3
 * 4 5 6
 * 7 8 0 (pour N=3)
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public class TaquinModel implements IObservable {

    // ----------------------------------------------------------------
    // Attributs
    // ----------------------------------------------------------------

    /** Taille de la grille (ex. 3 pour un Taquin 3×3). */
    private final int taille;

    /** Grille de jeu : grille[ligne][colonne] = numéro de la tuile (0 = vide). */
    private int[][] grille;

    /** Position actuelle de la case vide dans la grille. */
    private Position positionVide;

    /** Nombre de coups joués depuis le début de la partie. */
    private int nombreCoups;

    /** Liste des observateurs abonnés (vues). */
    private final List<IObservateur> observateurs = new ArrayList<>();

    // ----------------------------------------------------------------
    // Constructeur
    // ----------------------------------------------------------------

    /**
     * Crée un nouveau modèle pour une grille de taille N×N
     * et mélange les tuiles de façon à obtenir une configuration résolvable.
     *
     * @param taille taille de la grille (3, 4 ou 5)
     */
    public TaquinModel(int taille) {
        if (taille < 2)
            throw new IllegalArgumentException("Taille minimale : 2");
        this.taille = taille;
        this.grille = new int[taille][taille];
        initialiserGrille();
        melangerGrille();
    }

    /**
     * Constructeur alternatif avec une grille déjà construite.
     * Utile pour les tests unitaires ou le solveur.
     *
     * @param grille tableau 2D représentant l'état initial
     */
    public TaquinModel(int[][] grille) {
        this.taille = grille.length;
        this.grille = copierGrille(grille);
        this.nombreCoups = 0;
        this.positionVide = trouverPositionVide();
    }

    // ----------------------------------------------------------------
    // Initialisation
    // ----------------------------------------------------------------

    /**
     * Remplit la grille dans l'ordre naturel :
     * 1 2 3
     * 4 5 6
     * 7 8 0
     */
    private void initialiserGrille() {
        int valeur = 1;
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille; c++) {
                grille[l][c] = (valeur == taille * taille) ? 0 : valeur;
                valeur++;
            }
        }
        positionVide = new Position(taille - 1, taille - 1);
        nombreCoups = 0;
    }

    /**
     * Mélange la grille en effectuant un grand nombre de mouvements aléatoires
     * à partir de l'état résolu. Cette méthode garantit que la configuration
     * obtenue est toujours résolvable (car on part d'un état valide).
     */
    private void melangerGrille() {
        // Nombre de mouvements aléatoires proportionnel à la taille
        int nbMouvements = taille * taille * 100;
        Direction[] directions = Direction.values();
        Direction derniere = null;

        for (int i = 0; i < nbMouvements; i++) {
            // Éviter de revenir immédiatement en arrière (serait inutile)
            List<Direction> possibles = new ArrayList<>();
            for (Direction d : directions) {
                if (estDeplacementValide(d) && (derniere == null || d != derniere.opposee())) {
                    possibles.add(d);
                }
            }
            if (possibles.isEmpty())
                continue;

            Direction choix = possibles.get((int) (Math.random() * possibles.size()));
            appliquerDeplacement(choix); // sans notifier (initialisation silencieuse)
            derniere = choix;
        }
        nombreCoups = 0; // On remet le compteur à zéro après le mélange
    }

    // ----------------------------------------------------------------
    // Logique de déplacement
    // ----------------------------------------------------------------

    /**
     * Vérifie si un déplacement de la case vide dans la direction donnée
     * est possible (reste dans les limites de la grille).
     *
     * @param dir la direction de déplacement de la case vide
     * @return true si le déplacement est légal
     */
    public boolean estDeplacementValide(Direction dir) {
        int nouvelleLigne = positionVide.getLigne() + dir.getDl();
        int nouvelleColonne = positionVide.getColonne() + dir.getDc();
        return nouvelleLigne >= 0 && nouvelleLigne < taille
                && nouvelleColonne >= 0 && nouvelleColonne < taille;
    }

    /**
     * Tente de déplacer la case vide dans la direction indiquée.
     * Si le déplacement est valide, met à jour la grille, incrémente
     * le compteur de coups et notifie les observateurs.
     *
     * @param dir direction souhaitée
     * @return true si le déplacement a été effectué, false sinon
     */
    public boolean deplacer(Direction dir) {
        if (!estDeplacementValide(dir))
            return false;

        appliquerDeplacement(dir);
        nombreCoups++;
        notifierObservateurs();
        return true;
    }

    /**
     * Applique physiquement l'échange entre la case vide et la case voisine
     * dans la direction donnée. Méthode interne (ne notifie pas les observateurs).
     */
    private void appliquerDeplacement(Direction dir) {
        int nouvelleLigne = positionVide.getLigne() + dir.getDl();
        int nouvelleColonne = positionVide.getColonne() + dir.getDc();

        // Échange des valeurs
        grille[positionVide.getLigne()][positionVide.getColonne()] = grille[nouvelleLigne][nouvelleColonne];
        grille[nouvelleLigne][nouvelleColonne] = 0;

        // Mise à jour de la position vide
        positionVide = new Position(nouvelleLigne, nouvelleColonne);
    }

    // ----------------------------------------------------------------
    // Détection de la victoire
    // ----------------------------------------------------------------

    /**
     * Vérifie si la grille est dans l'état final résolu.
     * L'état final est : 1 2 3 … (N²-1) 0
     *
     * @return true si le joueur a gagné
     */
    public boolean estResolu() {
        int attendu = 1;
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille; c++) {
                int attenduFinal = (attendu == taille * taille) ? 0 : attendu;
                if (grille[l][c] != attenduFinal)
                    return false;
                attendu++;
            }
        }
        return true;
    }

    // ----------------------------------------------------------------
    // Utilitaires
    // ----------------------------------------------------------------

    /**
     * Réinitialise la grille dans l'ordre naturel résolu.
     */
    public void reinitialiser() {
        initialiserGrille();
        notifierObservateurs();
    }

    /**
     * Mélange à nouveau la grille et réinitialise le compteur.
     */
    public void nouvellePartie() {
        initialiserGrille();
        melangerGrille();
        notifierObservateurs();
    }

    /**
     * Retrouve la position de la case vide (valeur 0) dans la grille.
     * Utilisé uniquement à la construction à partir d'un tableau brut.
     */
    private Position trouverPositionVide() {
        for (int l = 0; l < taille; l++)
            for (int c = 0; c < taille; c++)
                if (grille[l][c] == 0)
                    return new Position(l, c);
        throw new IllegalStateException("Grille invalide : aucune case vide (0) trouvée.");
    }

    /**
     * Copie profonde d'un tableau 2D.
     */
    private int[][] copierGrille(int[][] source) {
        int[][] copie = new int[source.length][];
        for (int i = 0; i < source.length; i++)
            copie[i] = Arrays.copyOf(source[i], source[i].length);
        return copie;
    }

    /**
     * Retourne une copie de la grille actuelle (pour ne pas exposer
     * le tableau interne directement aux vues ou au solveur).
     */
    public int[][] getGrilleCopie() {
        return copierGrille(grille);
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public int getTaille() {
        return taille;
    }

    public int getValeur(int ligne, int colonne) {
        return grille[ligne][colonne];
    }

    public Position getPositionVide() {
        return positionVide;
    }

    public int getNombreCoups() {
        return nombreCoups;
    }

    // ----------------------------------------------------------------
    // Patron Observer — IObservable
    // ----------------------------------------------------------------

    @Override
    public void ajouterObservateur(IObservateur obs) {
        if (obs != null && !observateurs.contains(obs))
            observateurs.add(obs);
    }

    @Override
    public void retirerObservateur(IObservateur obs) {
        observateurs.remove(obs);
    }

    @Override
    public void notifierObservateurs() {
        // On itère sur une copie pour éviter les ConcurrentModificationException
        for (IObservateur obs : new ArrayList<>(observateurs))
            obs.mettreAJour(this);
    }

    // ----------------------------------------------------------------
    // Représentation textuelle (debug / vue console)
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int largeur = String.valueOf(taille * taille - 1).length(); // nb chiffres max
        for (int l = 0; l < taille; l++) {
            sb.append("|");
            for (int c = 0; c < taille; c++) {
                int val = grille[l][c];
                if (val == 0)
                    sb.append(String.format(" %" + largeur + "s |", " "));
                else
                    sb.append(String.format(" %" + largeur + "d |", val));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}