package src;

import src.controller.TaquinController;
import src.view.VueConsole;

/**
 * ============================================================
 * Point d'entrée principal du jeu de Taquin.
 * ============================================================
 *
 * Usage :
 * java Main → console, grille 3x3
 * java Main 4 → console, grille 4x4
 * java Main 3 graphique → graphique (disponible a l'etape 3)
 *
 * Architecture MVC — cablage :
 * 1. On cree le Controleur (qui cree le Modele).
 * 2. On cree la Vue souhaitee en lui passant le Controleur.
 * 3. On enregistre la Vue aupres du Controleur (-> Observer).
 * 4. On demarre.
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version
// 2024-06.
public class Main {

    public static void main(String[] args) {

        // --- Lecture des arguments ---
        int taille = 3;
        String mode = "console";

        if (args.length >= 1) {
            try {
                taille = Integer.parseInt(args[0]);
                if (taille < 2 || taille > 6) {
                    System.err.println("Taille invalide (" + args[0]
                            + "). Valeurs acceptees : 2 a 6. Taille 3 utilisee.");
                    taille = 3;
                }
            } catch (NumberFormatException e) {
                System.err.println("Argument invalide : \"" + args[0]
                        + "\". Taille 3 utilisee.");
            }
        }

        if (args.length >= 2) {
            mode = args[1].toLowerCase();
        }

        // --- Cablage MVC ---
        TaquinController controller = new TaquinController(taille);

        switch (mode) {
            case "graphique":
            case "swing":
            case "gui":
                // VueGraphique sera ajoutee a l'etape 3.
                System.out.println("Mode graphique disponible a l'etape 3.");
                System.out.println("Lancement en mode console...");
                lancerConsole(controller);
                break;

            case "console":
            default:
                lancerConsole(controller);
                break;
        }
    }

    private static void lancerConsole(TaquinController controller) {
        VueConsole vue = new VueConsole(controller);
        controller.ajouterVue(vue); // enregistre aussi comme IObservateur
        controller.demarrer(); // deleguee a vue.demarrer()
    }
}