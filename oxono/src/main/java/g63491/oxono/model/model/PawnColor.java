package g63491.oxono.model.model;

/**
 * Enum representing the color of a pawn in the game.
 * Each color is associated with an ANSI escape code for text formatting.
 */
public enum PawnColor {
    /**
     * Black color with its associated ANSI escape code.
     */
    BLACK("\033[0;37m"),

    /**
     * Pink color with its associated ANSI escape code.
     */
    PINK("\033[0;31m");

    /**
     * The ANSI escape code associated with the color.
     */
    private final String code;

    /**
     * Constructs a PawnColor with the specified ANSI escape code.
     *
     * @param code The ANSI escape code to associate with the color.
     */
    PawnColor(String code) {
        this.code = code;
    }

    /**
     * Returns the ANSI escape code associated with the color.
     *
     * @return The ANSI escape code as a string.
     */
    @Override
    public String toString() {
        return code;
    }
}


