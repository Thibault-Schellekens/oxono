package g63491.oxono.model.strategy;

import java.util.List;

import g63491.oxono.model.model.*;

import java.util.Random;

/**
 * Class implementing a random strategy for the Oxono game.
 */
public class RandomStrategy implements PlayerStrategy {

    /**
     * Chooses a random action for the given player based on the current board state.
     *
     * @param board The current state of the game board.
     * @param player The player making the move.
     * @return A randomly chosen move.
     */
    @Override
    public Move chooseAction(Board board, Player player) {
        List<Move> moves = board.generateAllMoves(player);
        return moves.get(new Random().nextInt(moves.size()));
    }

}