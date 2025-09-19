package g63491.oxono.model.observer;

/**
 * Interface representing an observable entity in the Oxono game.
 * Observers can be registered, removed, and notified of game events.
 */
public interface Observable {

    /**
     * Registers an observer to receive notifications of game events.
     *
     * @param o The observer to register.
     */
    void registerObserver(Observer o);

    /**
     * Removes a previously registered observer.
     *
     * @param o The observer to remove.
     */
    void removeObserver(Observer o);

    /**
     * Notifies all registered observers of a game event.
     *
     * @param event The game event to notify observers about.
     */
    void notifyObservers(GameEvent event);
}