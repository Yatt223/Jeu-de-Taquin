package src.observer;

/**
 * Interface du patron Observer — côté Observateur.
 *
 * Toutes les vues (VueConsole, VueGraphique) implémenteront
 * cette interface pour être notifiées des changements du modèle.
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public interface IObservateur {

    /**
     * Appelé par le modèle observable dès que son état change.
     * La vue peut alors se rafraîchir en lisant le modèle.
     *
     * @param source l'objet observable qui a changé (le TaquinModel)
     */
    void mettreAJour(IObservable source);
}