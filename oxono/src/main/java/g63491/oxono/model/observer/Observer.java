package g63491.oxono.model.observer;

import g63491.oxono.model.model.Game;

/**
 * Interface representing an observer in the Oxono game.
 * Observers are notified of game events and can update accordingly.
 */
public interface Observer {

    /**
     * Updates the observer with the given game state and event.
     *
     * @param game The current state of the game.
     * @param event The event that occurred in the game.
     */
    void update(Game game, GameEvent event);
}