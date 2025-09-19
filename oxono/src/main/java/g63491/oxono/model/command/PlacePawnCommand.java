package g63491.oxono.model.command;

import g63491.oxono.model.model.*;

/**
 * Command to place a pawn on the board.
 * Implements the Command interface.
 */
public class PlacePawnCommand implements Command {

    private Board board;
    private Position pos;
    private Pawn pawn;
    private Player player;

    /**
     * Constructs a PlacePawnCommand with the specified board, position, pawn, and player.
     *
     * @param board The game board.
     * @param pos The position to place the pawn.
     * @param pawn The pawn to place.
     * @param player The player placing the pawn.
     */
    public PlacePawnCommand(Board board, Position pos, Pawn pawn, Player player) {
        this.board = board;
        this.pos = pos;
        this.pawn = pawn;
        this.player = player;
    }

    /**
     * Executes the command to place the pawn on the board and remove it from the player's inventory.
     */
    @Override
    public void execute() {
        board.placePawn(pawn, pos);
        player.removePawn(pawn);
    }

    /**
     * Unexecutes the command by removing the pawn from the board and adding it back to the player's inventory.
     */
    @Override
    public void unexecute() {
        board.removePiece(pos);
        player.add(pawn);
    }

    /**
     * Retrieves the mark of the moved piece.
     *
     * @return The mark of the moved piece, or null if not applicable.
     */
    @Override
    public Mark getMovedMark() {
        return null;
    }

    /**
     * Retrieves the position where the pawn is placed.
     *
     * @return The position of the pawn.
     */
    public Position getPosition() {
        return pos;
    }

    /**
     * Retrieves the pawn being placed.
     *
     * @return The pawn being placed.
     */
    public Pawn getPawn() {
        return pawn;
    }
}