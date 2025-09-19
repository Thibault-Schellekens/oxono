package g63491.oxono.model.model;

/**
 * Represents a Totem, a specific type of game piece marked with either 'X' or 'O'.
 */
public class Totem extends Piece {

    /**
     * Constructs a new Totem object with the specified mark.
     *
     * @param mark The mark (X or O) to assign to this Totem.
     */
    public Totem(Mark mark) {
        super(mark);
    }

    /**
     * Returns the string representation of the totem's mark with a specific color formatting.
     *
     * @return A string representing the mark of the totem, styled with a cyan color.
     */
    @Override
    public String toString() {
        return "\u001B[36m" + getMark().toString() + "\u001B[0m";
    }


}