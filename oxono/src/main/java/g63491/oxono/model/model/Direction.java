package g63491.oxono.model.model;

/**
 * Represents a Direction and its associated values in a grid.
 */
public enum Direction {
    /**
     * Represents the direction Up, which moves one square up.
     */
    UP(-1, 0),
    /**
     * Represents the direction Right, which moves one square right.
     */
    RIGHT(0, 1),
    /**
     * Represents the direction Down, which moves one square down.
     */
    DOWN(1, 0),
    /**
     * Represents the direction LEFT, which moves one square left.
     */
    LEFT(0, -1);

    private final int row;
    private final int col;

    Direction(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the row.
     * @return the row
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column.
     * @return the column.
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns the opposite of a Direction, which is the opposite direction by a 180° angle.
     *
     * @return the opposite direction
     */
    public Direction opposite() {
        return Direction.values()[(this.ordinal() + values().length/2) % values().length];
    }
}

