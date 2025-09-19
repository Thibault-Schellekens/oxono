package g63491.oxono.model.model;

import java.util.Objects;

/**
 * Abstract class representing a game piece with a specific mark.
 * The mark indicates a specific symbol, such as 'X' or 'O', that identifies the piece.
 */
public abstract class Piece {

    private Mark mark;
    /**
     * Constructs a Piece object with the specified mark.
     *
     * @param mark The mark (X or O) to assign to this piece.
     */
    public Piece(Mark mark) {
        this.mark = mark;
    }

    /**
     * Retrieves the mark associated with this piece.
     *
     * @return The mark (X or O) assigned to this piece.
     */
    public Mark getMark() {
        return mark;
    }

    /**
     * Returns a string representation of the Piece by combining the string representation of its Mark
     * and a reset ANSI escape sequence.
     *
     * @return the string representation of the Piece, which includes the Mark and a reset ANSI escape sequence.
     */
    @Override
    public String toString() {
        return mark.toString() + "\u001B[0m";
    }

}
