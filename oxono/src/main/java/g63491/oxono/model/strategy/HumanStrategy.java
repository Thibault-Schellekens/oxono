package g63491.oxono.model.strategy;

import g63491.oxono.model.model.Board;
import g63491.oxono.model.model.Player;

/**
 * Class representing the strategy for a human player in the Oxono game.
 */
public class HumanStrategy implements PlayerStrategy {

    /**
     * Chooses an action for the human player based on the current board state.
     * This implementation always returns null.
     *
     * @param board The current state of the game board.
     * @param player The human player making the move.
     * @return Always returns null.
     */
    @Override
    public Move chooseAction(Board board, Player player) {
        return null;
    }
}