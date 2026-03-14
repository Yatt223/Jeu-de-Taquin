package src.view;


import src.model.TaquinModel;

/**
 * ============================================================
 *  Interface IVue — couche V du MVC.
 * ============================================================
 *
 * Contrat que toutes les vues (console, graphique, ...) doivent
 * respecter. Le contrôleur ne connaît que cette interface :
 * il ne sait jamais si la vue est en console ou en Swing.
 *
 * Cycle de vie d'une vue :
 *  1. Le contrôleur appelle demarrer() pour lancer la boucle.
 *  2. La vue implémente aussi IObservateur : à chaque changement
 *     du modèle, mettreAJour() est appelé automatiquement.
 *  3. Le contrôleur appelle afficherMessage() pour tout retour
 *     contextuel (coup invalide, victoire, erreur…).
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public interface IVue {

    /**
     * Lance la vue et démarre la boucle d'interaction.
     * Pour la console : boucle while(non résolu).
     * Pour le graphique : ouvre la fenêtre Swing (non bloquant).
     */
    void demarrer();

    /**
     * Rafraîchit l'affichage à partir de l'état actuel du modèle.
     * Appelé par le patron Observer (mettreAJour) et au démarrage.
     *
     * @param model l'état actuel du jeu à afficher
     */
    void afficher(TaquinModel model);

    /**
     * Affiche un message contextuel à l'utilisateur
     * (erreur, info, confirmation de victoire…).
     *
     * @param message le texte à afficher
     */
    void afficherMessage(String message);
}