package src.observer;

/**
 * Interface du patron Observer — côté Sujet observable.
 *
 * Le TaquinModel implémente cette interface pour pouvoir
 * notifier les vues (console, graphique) sans les connaître.
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public interface IObservable {

    /**
     * Abonne un observateur aux changements d'état.
     * @param obs l'observateur à ajouter
     */
    void ajouterObservateur(IObservateur obs);

    /**
     * Désabonne un observateur.
     * @param obs l'observateur à retirer
     */
    void retirerObservateur(IObservateur obs);

    /**
     * Notifie tous les observateurs abonnés qu'un changement a eu lieu.
     * Appelé automatiquement par le modèle après chaque modification d'état.
     */
    void notifierObservateurs();
}