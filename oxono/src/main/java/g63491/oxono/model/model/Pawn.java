package g63491.oxono.model.model;

/**
 * Class representing a Pawn in the game, which extends the Piece class.
 * A Pawn has a specific color in addition to the mark inherited from Piece.
 */
public class Pawn extends Piece {

    /**
     * The color of the pawn.
     */
    private PawnColor pawnColor;

    /**
     * Constructs a Pawn object with the specified mark and color.
     *
     * @param mark The mark (X or O) to assign to this pawn.
     * @param pawnColor The color to assign to this pawn.
     */
    public Pawn(Mark mark, PawnColor pawnColor) {
        super(mark);
        this.pawnColor = pawnColor;
    }

    /**
     * Retrieves the color of this pawn.
     *
     * @return The color assigned to this pawn.
     */
    public PawnColor getColor() {
        return pawnColor;
    }

    /**
     * Returns a string representation of the Pawn by combining the string representation of its color
     * and the string representation of its mark.
     *
     * @return the string representation of the Pawn, which includes the color and the mark.
     */
    @Override
    public String toString() {
        return pawnColor.toString() + super.toString();
    }

}
