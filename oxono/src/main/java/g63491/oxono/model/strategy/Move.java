package g63491.oxono.model.strategy;

import g63491.oxono.model.model.Mark;
import g63491.oxono.model.model.PawnColor;
import g63491.oxono.model.model.Position;

/**
 * Record representing a move in the Oxono game.
 *
 * @param mark The mark associated with the move.
 * @param from The starting position of the move.
 * @param to The ending position of the move.
 * @param pawnPos The position of the pawn involved in the move.
 * @param color The color of the pawn involved in the move.
 */
public record Move(Mark mark, Position from, Position to, Position pawnPos, PawnColor color) {
    /**
     * Returns a string representation of the move.
     *
     * @return A string representation of the move.
     */
    @Override
    public String toString() {
        return "Move{" +
                "mark=" + mark +
                ", from=" + from +
                ", to=" + to +
                ", pawnPos=" + pawnPos +
                '}';
    }
}