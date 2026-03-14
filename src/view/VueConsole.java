package src.view;


import java.util.Scanner;

import src.controller.TaquinController;
import src.model.TaquinModel;
import src.observer.IObservable;
import src.observer.IObservateur;

/**
 * ============================================================
 *  Vue Console — affichage et saisie dans le terminal.
 * ============================================================
 *
 * Implémente IVue (contrat MVC côté vue) et IObservateur
 * (patron Observer) pour être notifiée automatiquement par
 * le modèle à chaque changement d'état.
 *
 * Cycle de vie :
 *  1. Le contrôleur appelle demarrer().
 *  2. La vue affiche la grille initiale et entre dans
 *     la boucle de saisie.
 *  3. Chaque saisie est transmise au contrôleur via
 *     traiterCommande().
 *  4. Quand le modèle change, mettreAJour() est appelé
 *     et rafraîchit l'affichage.
 */

// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public class VueConsole implements IVue, IObservateur {

    // ----------------------------------------------------------------
    // Attributs
    // ----------------------------------------------------------------

    private final TaquinController controller;
    private final Scanner scanner;

    /** Dernier message reçu du contrôleur à afficher après la grille. */
    private String dernierMessage = "";

    // ----------------------------------------------------------------
    // Constructeur
    // ----------------------------------------------------------------

    /**
     * @param controller le contrôleur auquel transmettre les commandes
     */
    public VueConsole(TaquinController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    // ----------------------------------------------------------------
    // IVue
    // ----------------------------------------------------------------

    /**
     * Démarre la boucle de jeu en console.
     * Bloquant : retourne uniquement quand l'utilisateur quitte.
     */
    @Override
    public void demarrer() {
        afficherBienvenue();
        afficher(controller.getModel());

        // Boucle principale de saisie
        while (true) {
            System.out.print("  > Votre commande : ");
            String saisie = scanner.nextLine();
            controller.traiterCommande(saisie);
            // Note : l'affichage de la grille est déclenché automatiquement
            // par le patron Observer (mettreAJour) après chaque coup valide.
        }
    }

    /**
     * Rafraîchit l'affichage complet : efface (simulation), grille, statut.
     */
    @Override
    public void afficher(TaquinModel model) {
        // Séparateur visuel pour simuler un "effacement" en console
        System.out.println();
        System.out.println("  ╔═══════════════════════════════╗");
        System.out.println("  ║        JEU DE TAQUIN          ║");
        System.out.println("  ╚═══════════════════════════════╝");
        System.out.println();

        // Grille
        afficherGrille(model);

        // Statut
        System.out.println("  Coups : " + model.getNombreCoups());

        // Message contextuel (coup invalide, victoire…)
        if (!dernierMessage.isEmpty()) {
            System.out.println();
            for (String ligne : dernierMessage.split("\n")) {
                System.out.println("  " + ligne);
            }
            dernierMessage = "";
        }
        System.out.println();
    }

    /**
     * Mémorise un message contextuel à afficher lors du prochain rafraîchissement.
     * Si aucun rafraîchissement n'est prévu (coup invalide), l'affiche immédiatement.
     */
    @Override
    public void afficherMessage(String message) {
        // Si c'est un message de fin de partie ou d'aide, on affiche tout de suite
        if (message.contains("Félicitations") || message.contains("╔") || message.contains("Au revoir")) {
            System.out.println();
            for (String ligne : message.split("\n")) {
                System.out.println("  " + ligne);
            }
            System.out.println();
        } else {
            // Pour les autres messages (coup invalide…), stocké pour le prochain afficher()
            dernierMessage = message;
            // Mais si le modèle n'a pas changé (coup invalide), on l'affiche quand même
            System.out.println("  !! " + message);
        }
    }

    // ----------------------------------------------------------------
    // IObservateur
    // ----------------------------------------------------------------

    /**
     * Appelé automatiquement par le modèle après chaque changement d'état.
     * On caste en TaquinModel car c'est le seul modèle que cette vue connaît.
     */
    @Override
    public void mettreAJour(IObservable source) {
        if (source instanceof TaquinModel) {
            dernierMessage = ""; // Le message sera affiché dans afficher()
            afficher((TaquinModel) source);
        }
    }

    // ----------------------------------------------------------------
    // Affichage de la grille
    // ----------------------------------------------------------------

    /**
     * Dessine la grille en ASCII art avec bordures.
     *
     * Exemple pour un 3×3 :
     *   ┌───┬───┬───┐
     *   │ 1 │ 2 │ 3 │
     *   ├───┼───┼───┤
     *   │ 4 │   │ 6 │
     *   ├───┼───┼───┤
     *   │ 7 │ 5 │ 8 │
     *   └───┴───┴───┘
     */
    private void afficherGrille(TaquinModel model) {
        int taille = model.getTaille();
        // Largeur d'une cellule : 1 espace + chiffres + 1 espace
        int maxDigits = String.valueOf(taille * taille - 1).length();
        int cellWidth = maxDigits + 2; // padding gauche + droite

        String horizontal = "─".repeat(cellWidth);

        // Ligne du haut
        System.out.print("  ┌");
        for (int c = 0; c < taille; c++) {
            System.out.print(horizontal + (c < taille - 1 ? "┬" : "┐"));
        }
        System.out.println();

        for (int l = 0; l < taille; l++) {
            // Ligne de valeurs
            System.out.print("  │");
            for (int c = 0; c < taille; c++) {
                int val = model.getValeur(l, c);
                if (val == 0) {
                    // Case vide : espace centré
                    System.out.print(" ".repeat(cellWidth) + "│");
                } else {
                    // Tuile numérotée, alignée à droite
                    String s = String.valueOf(val);
                    int paddingLeft  = (cellWidth - s.length()) / 2 + (cellWidth - s.length()) % 2;
                    int paddingRight = (cellWidth - s.length()) / 2;
                    System.out.print(" ".repeat(paddingLeft) + s + " ".repeat(paddingRight) + "│");
                }
            }
            System.out.println();

            // Séparateur ou ligne du bas
            if (l < taille - 1) {
                System.out.print("  ├");
                for (int c = 0; c < taille; c++) {
                    System.out.print(horizontal + (c < taille - 1 ? "┼" : "┤"));
                }
                System.out.println();
            }
        }

        // Ligne du bas
        System.out.print("  └");
        for (int c = 0; c < taille; c++) {
            System.out.print(horizontal + (c < taille - 1 ? "┴" : "┘"));
        }
        System.out.println();
    }

    // ----------------------------------------------------------------
    // Message de bienvenue
    // ----------------------------------------------------------------

    private void afficherBienvenue() {
        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════╗");
        System.out.println("  ║        BIENVENUE AU JEU DE TAQUIN     ║");
        System.out.println("  ║                                       ║");
        System.out.println("  ║  Remettez les tuiles dans l'ordre :   ║");
        System.out.println("  ║   1  2  3                             ║");
        System.out.println("  ║   4  5  6   avec [ ] en bas à droite  ║");
        System.out.println("  ║   7  8  [ ]                           ║");
        System.out.println("  ║                                       ║");
        System.out.println("  ║  Tapez ? pour afficher l'aide.        ║");
        System.out.println("  ╚═══════════════════════════════════════╝");
        System.out.println();
    }
}