package g63491.oxono.model.command;

import g63491.oxono.model.model.Board;
import g63491.oxono.model.model.Mark;
import g63491.oxono.model.model.Position;
import g63491.oxono.model.model.Totem;

/**
 * Command to play a totem on the board.
 * Implements the Command interface.
 */
public class PlayTotemCommand implements Command {

    private Board board;
    private Totem totem;
    private Position oldPos;
    private Position toPos;

    /**
     * Constructs a PlayTotemCommand with the specified board, totem, old position, and new position.
     *
     * @param board The game board.
     * @param totem The totem to be moved.
     * @param oldPos The original position of the totem.
     * @param toPos The new position to move the totem to.
     */
    public PlayTotemCommand(Board board, Totem totem, Position oldPos, Position toPos) {
        this.board = board;
        this.totem = totem;
        this.oldPos = oldPos;
        this.toPos = toPos;
    }

    /**
     * Executes the command to move the totem to the new position.
     */
    @Override
    public void execute() {
        board.moveTotem(totem, toPos);
    }

    /**
     * Unexecutes the command by moving the totem back to its original position.
     */
    @Override
    public void unexecute() {
        board.removePiece(toPos);
        board.placeTotem(totem, oldPos);
    }

    /**
     * Retrieves the mark of the moved piece.
     *
     * @return The mark of the moved piece.
     */
    @Override
    public Mark getMovedMark() {
        return board.getPiece(toPos).getMark();
    }

    /**
     * Retrieves the new position of the totem.
     *
     * @return The new position of the totem.
     */
    public Position getToPos() {
        return toPos;
    }

    /**
     * Retrieves the original position of the totem.
     *
     * @return The original position of the totem.
     */
    public Position getOldPos() {
        return oldPos;
    }
}