package g63491.oxono.model.strategy;

import g63491.oxono.model.model.Board;
import g63491.oxono.model.model.Player;

/**
 * Interface representing a strategy for a player in the Oxono game.
 */
public interface PlayerStrategy {

    /**
     * Chooses the best action for the given player based on the current board state.
     *
     * @param board The current state of the game board.
     * @param player The player making the move.
     * @return The best move chosen by the strategy.
     */
    Move chooseAction(Board board, Player player);

}