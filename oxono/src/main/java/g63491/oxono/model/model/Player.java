package g63491.oxono.model.model;

import g63491.oxono.model.strategy.Move;
import g63491.oxono.model.strategy.PlayerStrategy;

import java.util.*;

/**
 * The {@code Player} class represents a player in the game,
 * who owns a set of pawns associated with a specific color and strategy.
 * Players can perform actions on the game board using their strategy.
 */
public class Player {
    private PawnColor pawnColor;
    private Map<Mark, List<Pawn>> pawns;
    private PlayerStrategy strategy;

    /**
     * Constructs a Player object with the specified pawn color and strategy.
     *
     * @param pawnColor the color of the pawn associated with the player
     * @param strategy the strategy used by the player during the game
     */
    public Player(PawnColor pawnColor, PlayerStrategy strategy) {
        this.pawnColor = pawnColor;
        this.strategy = strategy;
        this.pawns = new EnumMap<>(Mark.class);
        initializePawns();
    }

    /**
     * Constructs a new {@code Player} with the specified color and no strategy.
     *
     * @param color the color of the player's pawns
     */
    public Player(PawnColor color) {
        this(color, null);
    }

    /**
     * Retrieves the strategy associated with the player.
     *
     * @return the strategy used by the player to decide actions during the game.
     */
    public PlayerStrategy getStrategy() {
        return strategy;
    }

    /**
     * Sets the strategy for this player to determine its actions in the game.
     *
     * @param strategy the {@code PlayerStrategy} to be assigned to this player,
     *                 which defines how the player chooses actions on the board
     *                 and interacts with the game.
     */
    public void setStrategy(PlayerStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Determines the player's next action based on the current state of the game board and the player's strategy.
     *
     * @param board the current game board
     * @return the {@code Move} object representing the action chosen by the player's strategy
     */
    public Move getAction(Board board) {
        return strategy.chooseAction(board, this);
    }

    /**
     * Adds a pawn to the list of pawns associated with its mark in the player's collection.
     *
     * @param pawn The pawn to be added. The pawn must have a mark and color that align with the player's configuration.
     */
    public void add(Pawn pawn) {
        pawns.get(pawn.getMark()).add(pawn);
    }

    /**
     * Retrieves the color associated with the player.
     *
     * @return the {@code PawnColor} representing the player's color.
     */
    public PawnColor getColor() {
        return pawnColor;
    }

    /**
     * Checks if the player has any pawns of the specified mark.
     *
     * @param mark the mark of the pawn to check (e.g., X or O)
     * @return true if the player has at least one pawn of the specified mark, false otherwise
     */
    public boolean hasPawn(Mark mark) {
        return !pawns.get(mark).isEmpty();
    }

    /**
     * Retrieves an available pawn for the specified mark.
     * If no pawn with the given mark is available, an empty {@code Optional} is returned.
     *
     * @param mark the mark of the pawn to retrieve, either {@code Mark.X} or {@code Mark.O}.
     * @return an {@code Optional} containing the first available pawn for the specified mark
     *         or an empty {@code Optional} if no such pawn exists.
     */
    public Optional<Pawn> getPawn(Mark mark) {
        return pawns.get(mark).stream().findFirst();
    }

    /**
     * Removes the specified pawn from the collection of pawns managed by the player.
     *
     * @param pawn the pawn to be removed; it must exist in the collection managed by the player.
     */
    public void removePawn(Pawn pawn) {
        pawns.get(pawn.getMark()).remove(pawn);
    }

    /**
     * Retrieves an unmodifiable list of pawns associated with the specified mark.
     *
     * @param mark the mark (X or O) for which pawns are to be retrieved
     * @return an unmodifiable list of pawns associated with the given mark
     */
    public List<Pawn> getPawns(Mark mark) {
        return Collections.unmodifiableList(pawns.get(mark));
    }

    /**
     * Checks if the player has any pawns remaining.
     *
     * @return {@code true} if there is at least one pawn in any list of pawns;
     *         {@code false} otherwise.
     */
    public boolean hasPawn() {
        return pawns.values().stream().anyMatch(list -> !list.isEmpty());
    }

    /**
     * Calculates the total number of remaining pawns for the player,
     * summing up the pawns associated with both {@code Mark.X} and {@code Mark.O}.
     *
     * @return the total count of remaining pawns for both {@code Mark.X} and {@code Mark.O}.
     */
    public int remainingCount() {
        return remainingCount(Mark.X) + remainingCount(Mark.O);
    }

    /**
     * Returns the number of pawns associated with the specified mark.
     *
     * @param mark the mark (e.g., X or O) whose pawn count is to be retrieved.
     * @return the count of pawns associated with the given mark.
     */
    public int remainingCount(Mark mark) {
        return pawns.get(mark).size();
    }

    /**
     * Returns a string representation of the player's pawn color.
     * The string is "BLACK" if the pawn color is {@code PawnColor.BLACK},
     * and "PINK" if the pawn color is {@code PawnColor.PINK}.
     *
     * @return the string representation of the player's pawn color.
     */
    @Override
    public String toString() {
        return (pawnColor == PawnColor.BLACK) ? "BLACK" : "PINK";
    }

    private void initializePawns() {
        for (Mark mark : Mark.values()) {
            pawns.put(mark, new ArrayList<>());
            for (int i = 0; i < 8; i++) {
                add(new Pawn(mark, pawnColor));
            }
        }
    }

}
