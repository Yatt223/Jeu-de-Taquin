package src.controller;


import java.util.ArrayList;
import java.util.List;

import src.model.Direction;
import src.model.TaquinModel;
import src.observer.IObservateur;
import src.view.IVue;

/**
 * ============================================================
 *  Contrôleur du Taquin — couche C du MVC.
 * ============================================================
 *
 * Responsabilités :
 *  - Recevoir les commandes de l'utilisateur (depuis n'importe quelle vue).
 *  - Les valider et déléguer la logique au modèle.
 *  - Enregistrer les vues comme observatrices du modèle.
 *  - Transmettre les messages de retour aux vues via IVue.
 *
 * Le contrôleur ne contient AUCUNE logique de jeu (c'est le rôle
 * du modèle) et AUCUN code d'affichage (c'est le rôle des vues).
 *
 * Il est possible d'attacher plusieurs vues simultanément
 * (ex. console + graphique en même temps).
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public class TaquinController {

    // ----------------------------------------------------------------
    // Attributs
    // ----------------------------------------------------------------

    /** Le modèle de jeu. */
    private final TaquinModel model;

    /** Les vues attachées à ce contrôleur. */
    private final List<IVue> vues = new ArrayList<>();

    // ----------------------------------------------------------------
    // Constructeurs
    // ----------------------------------------------------------------

    /**
     * @param taille taille de la grille (3, 4 ou 5)
     */
    public TaquinController(int taille) {
        this.model = new TaquinModel(taille);
    }

    /**
     * Constructeur avec un modèle existant (utile pour les tests).
     *
     * @param model modèle déjà initialisé
     */
    public TaquinController(TaquinModel model) {
        this.model = model;
    }

    // ----------------------------------------------------------------
    // Gestion des vues
    // ----------------------------------------------------------------

    /**
     * Attache une vue au contrôleur.
     * La vue est automatiquement enregistrée comme observatrice du modèle
     * si elle implémente IObservateur.
     *
     * @param vue la vue à attacher
     */
    public void ajouterVue(IVue vue) {
        if (vue == null) throw new IllegalArgumentException("La vue ne peut pas être null.");
        vues.add(vue);
        if (vue instanceof IObservateur) {
            model.ajouterObservateur((IObservateur) vue);
        }
    }

    // ----------------------------------------------------------------
    // Commandes utilisateur
    // ----------------------------------------------------------------

    /**
     * Traite une commande de déplacement saisie par l'utilisateur.
     *
     * Commandes de direction (insensible à la casse) :
     *   H / HAUT / Z / 8   → HAUT
     *   B / BAS  / S / 2   → BAS
     *   G / GAUCHE / A / 4 → GAUCHE
     *   D / DROITE / F / 6 → DROITE
     *
     * Commandes spéciales :
     *   N / NOUVEAU → nouvelle partie
     *   R / RESET   → réinitialiser
     *   ? / AIDE    → aide
     *   Q / QUITTER → quitter
     *
     * @param saisie la chaîne brute de l'utilisateur
     */
    public void traiterCommande(String saisie) {
        if (saisie == null || saisie.isBlank()) {
            notifierVues("Commande vide. Tapez ? pour l'aide.");
            return;
        }

        String cmd = saisie.trim().toUpperCase();

        // --- Commandes spéciales ---
        switch (cmd) {
            case "QUITTER": case "EXIT":
                notifierVues("Au revoir !");
                System.exit(0);
                return;
            case "RESET":  case "R":
                reinitialiser();
                return;
            case "NOUVEAU": case "N":
                nouvellePartie();
                return;
            case "AIDE":   case "?":
                notifierVues(getAide());
                return;
        }

        // --- Conversion en Direction ---
        Direction dir = parseDirection(cmd);
        if (dir == null) {
            notifierVues("Direction inconnue : \"" + saisie.trim()
                         + "\". Tapez ? pour l'aide.");
            return;
        }

        // --- Délégation au modèle ---
        // Le modèle notifie lui-même les observateurs si le déplacement réussit.
        boolean ok = model.deplacer(dir);

        if (!ok) {
            notifierVues("Mouvement impossible dans cette direction !");
            return;
        }

        // --- Détection de la victoire ---
        if (model.estResolu()) {
            notifierVues("Félicitations ! Puzzle résolu en "
                         + model.getNombreCoups() + " coup(s) !");
        }
    }

    /**
     * Rejoue automatiquement une liste de directions (issue du solveur A*).
     * Exécuté dans un thread séparé pour ne pas bloquer la vue graphique.
     *
     * @param directions suite de mouvements à rejouer
     * @param delaiMs    pause en ms entre chaque coup (0 = instantané)
     */
    public void rejouerSolution(List<Direction> directions, int delaiMs) {
        new Thread(() -> {
            for (Direction dir : directions) {
                model.deplacer(dir);
                if (delaiMs > 0) {
                    try { Thread.sleep(delaiMs); }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            if (model.estResolu()) {
                notifierVues("Résolu automatiquement en "
                             + directions.size() + " coup(s) !");
            }
        }).start();
    }

    /**
     * Réinitialise la grille à l'état résolu.
     */
    public void reinitialiser() {
        model.reinitialiser();
        notifierVues("Grille réinitialisée.");
    }

    /**
     * Lance une nouvelle partie avec une grille mélangée.
     */
    public void nouvellePartie() {
        model.nouvellePartie();
        notifierVues("Nouvelle partie ! Bonne chance.");
    }

    /**
     * Démarre toutes les vues attachées.
     * Doit être appelé après avoir ajouté au moins une vue.
     */
    public void demarrer() {
        if (vues.isEmpty()) {
            throw new IllegalStateException(
                "Aucune vue attachée. Appelez ajouterVue() d'abord.");
        }
        for (IVue vue : vues) {
            vue.demarrer();
        }
    }

    // ----------------------------------------------------------------
    // Getter
    // ----------------------------------------------------------------

    public TaquinModel getModel() { return model; }

    // ----------------------------------------------------------------
    // Méthodes privées
    // ----------------------------------------------------------------

    /** Envoie un message à toutes les vues attachées. */
    private void notifierVues(String message) {
        for (IVue vue : vues) {
            vue.afficherMessage(message);
        }
    }

    /**
     * Convertit une chaîne normalisée (uppercase, trimée) en Direction.
     * Accepte les alias français, anglais et numpad.
     */
    private Direction parseDirection(String cmd) {
        switch (cmd) {
            case "H": case "HAUT":   case "UP":   case "Z": case "8": return Direction.HAUT;
            case "B": case "BAS":    case "DOWN": case "S": case "2": return Direction.BAS;
            case "G": case "GAUCHE": case "LEFT": case "A": case "4": return Direction.GAUCHE;
            case "D": case "DROITE": case "RIGHT":case "F": case "6": return Direction.DROITE;
            default: return null;
        }
    }

    /** Texte d'aide affiché à la demande. */
    private String getAide() {
        return
            "╔══════════════════════════════════════╗\n" +
            "║         COMMANDES DU TAQUIN          ║\n" +
            "╠══════════════════════════════════════╣\n" +
            "║  H / Z / 8     -> Deplacer HAUT      ║\n" +
            "║  B / S / 2     -> Deplacer BAS       ║\n" +
            "║  G / A / 4     -> Deplacer GAUCHE    ║\n" +
            "║  D / F / 6     -> Deplacer DROITE    ║\n" +
            "╠══════════════════════════════════════╣\n" +
            "║  N / NOUVEAU   -> Nouvelle partie    ║\n" +
            "║  R / RESET     -> Reinitialiser      ║\n" +
            "║  ? / AIDE      -> Cette aide         ║\n" +
            "║  Q / QUITTER   -> Quitter            ║\n" +
            "╚══════════════════════════════════════╝";
    }
}