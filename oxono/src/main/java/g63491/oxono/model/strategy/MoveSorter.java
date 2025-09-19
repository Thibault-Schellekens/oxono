package g63491.oxono.model.strategy;

import g63491.oxono.model.model.Position;

import java.util.List;

/**
 * Class responsible for sorting moves in the Oxono game.
 */
public class MoveSorter {

    /**
     * Orders the list of moves based on their evaluated scores.
     *
     * @param moves The list of moves to be ordered.
     */
    public static void orderMoves(List<Move> moves) {
        moves.sort((a, b) -> {
            int scoreA = evaluateMove(a);
            int scoreB = evaluateMove(b);
            return Integer.compare(scoreB, scoreA);
        });
    }

    /**
     * Evaluates a move and returns its score.
     *
     * @param move The move to be evaluated.
     * @return The score of the move.
     */
    private static int evaluateMove(Move move) {
        Position to = move.to();
        Position pos = move.pawnPos();
        return distanceFromCenter(pos) - distanceFromCenter(to);
    }

    /**
     * Calculates the distance of a position from the center of the board.
     *
     * @param pos The position to be evaluated.
     * @return The distance from the center.
     */
    private static int distanceFromCenter(Position pos) {
        double centerX = (double) (6 - 1) / 2;
        double centerY = (double) (6 - 1) / 2;
        double distance = ((Math.abs(pos.row() - centerX) + Math.abs(pos.col() - centerY)) * 32) + (pos.row() + pos.col() * 2);
        double maxDistance = centerX + centerY;
        return (int) (maxDistance - distance);
    }
}