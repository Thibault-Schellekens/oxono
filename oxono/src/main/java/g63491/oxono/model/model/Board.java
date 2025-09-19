package g63491.oxono.model.model;

import g63491.oxono.model.exception.OxonoException;
import g63491.oxono.model.strategy.Move;

import java.util.*;

/**
 * Class representing the game board.
 * Manages the placement and movement of pieces and totems.
 */
public class Board {
    private Piece[][] board;
    private final Map<Mark, Position> totemPositions;
    private final int size;

/**
 * Constructs a Board with the specified size.
 *
 * @param size The size of the board.
 * @throws OxonoException if the size is less than or equal to zero.
 */
public Board(int size) {
    if (size <= 0) {
        throw new OxonoException("Size must be positive: " + size);
    }
    this.size = size;
    this.board = new Piece[size][size];
    this.totemPositions = new EnumMap<>(Mark.class);
}

    /**
     * Retrieves the size of the board.
     *
     * @return The size of the board.
     */
    public int getSize() {
        return size;
    }

    /**
     * Retrieves the position of the totem for the specified mark.
     *
     * @param mark The mark of the totem.
     * @return The position of the totem.
     */
    public Position getTotemPosition(Mark mark) {
        return totemPositions.get(mark);
    }

    /**
     * Retrieves the piece at the specified position.
     *
     * @param p The position on the board.
     * @return The piece at the specified position.
     * @throws OxonoException if the position is out of bounds.
     */
    public Piece getPiece(Position p) {
        validatePosition(p);
        return board[p.row()][p.col()];
    }

    /**
     * Removes the piece at the specified position.
     *
     * @param p The position on the board.
     * @throws OxonoException if the position is out of bounds.
     */
    public void removePiece(Position p) {
        validatePosition(p);
        if (board[p.row()][p.col()] instanceof Totem totem) {
            totemPositions.remove(totem.getMark());
        }
        board[p.row()][p.col()] = null;
    }

    /**
     * Places a pawn at the specified position.
     *
     * @param pawn The pawn to place.
     * @param pawnPos The position to place the pawn.
     * @throws OxonoException if the pawn placement is invalid.
     */
    public void placePawn(Pawn pawn, Position pawnPos) {
        validatePawnPlacement(pawnPos, getTotemPosition(pawn.getMark()));
        setPiece(pawn, pawnPos);
    }

    /**
     * Places a pawn at the specified position for testing purposes.
     *
     * @param pawn The pawn to place.
     * @param pawnPos The position to place the pawn.
     * @throws OxonoException if the pawn placement is invalid.
     */
    public void placePawnTest(Pawn pawn, Position pawnPos) {
        validateBasicPawnPlacement(pawnPos);
        setPiece(pawn, pawnPos);
    }

    /**
     * Places a totem at the specified position.
     *
     * @param totem The totem to place.
     * @param position The position to place the totem.
     * @throws OxonoException if the totem placement is invalid.
     */
    public void placeTotem(Totem totem, Position position) {
        validateTotemPlacement(position);
        setPiece(totem, position);
        totemPositions.put(totem.getMark(), position);
    }

    /**
     * Moves a totem to the specified position.
     *
     * @param totem The totem to move.
     * @param toPos The position to move the totem to.
     * @throws OxonoException if the totem move is invalid.
     */
    public void moveTotem(Totem totem, Position toPos) {
        Position fromPos = totemPositions.get(totem.getMark());
        if (!isValidTotemMove(fromPos, toPos)) {
            throw new OxonoException("Invalid totem move: " + toPos);
        }
        removePiece(fromPos);
        setPiece(totem, toPos);
        totemPositions.put(totem.getMark(), toPos);
    }

    /**
     * Retrieves the valid placements for a piece at the specified position.
     *
     * @param p The position of the piece.
     * @param isTotem Whether the piece is a totem.
     * @return A list of valid placements for the piece.
     */
    public List<Position> validPlacements(Position p, boolean isTotem) {
        return isSquareSurrounded(p) ?
                getValidPlacementsForSurroundedPiece(p, isTotem) :
                getValidPlacementsForUnsurroundedPiece(p, isTotem);
    }

    /**
     * Checks if the game is won by the specified player.
     *
     * @param mark The mark of the player.
     * @param pawnColor The color of the player.
     * @param p The position of the last move.
     * @return True if the game is won, false otherwise.
     */
    public boolean checkWin(Mark mark, PawnColor pawnColor, Position p) {
        return checkLine(pawnColor, mark, p, Direction.RIGHT)
                || checkLine(pawnColor, mark, p, Direction.UP);
    }

    /**
     * Retrieves all empty positions on the board.
     *
     * @return A list of all empty positions on the board.
     */
    public List<Position> getAllEmptyPositions() {
        List<Position> emptyPositions = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                Position pos = new Position(i, j);
                if (isSquareEmpty(pos)) {
                    emptyPositions.add(pos);
                }
            }
        }
        return emptyPositions;
    }

    /**
     * Sets a piece at the specified position.
     *
     * @param piece The piece to set.
     * @param pos The position to set the piece.
     * @throws OxonoException if the position is out of bounds.
     */
    private void setPiece(Piece piece, Position pos) {
        validatePosition(pos);
        board[pos.row()][pos.col()] = piece;
    }

    /**
     * Validates that the position is within the bounds of the board.
     *
     * @param p The position to validate.
     * @throws OxonoException if the position is out of bounds.
     */
    private void validatePosition(Position p) {
        if (!isInBounds(p)) {
            throw new OxonoException("Position " + p + " is not in board bounds");
        }
    }

    /**
     * Validates the placement of a pawn.
     *
     * @param pawnPos The position to place the pawn.
     * @param totemPos The position of the totem.
     * @throws OxonoException if the pawn placement is invalid.
     */
    private void validatePawnPlacement(Position pawnPos, Position totemPos) {
        if (!isPawnPlacementValid(pawnPos, totemPos)) {
            throw new OxonoException("Invalid pawn placement: " + pawnPos);
        }
    }

    /**
     * Validates the basic placement of a pawn for testing purposes.
     *
     * @param pawnPos The position to place the pawn.
     * @throws OxonoException if the pawn placement is invalid.
     */
    private void validateBasicPawnPlacement(Position pawnPos) {
        if (!isInBounds(pawnPos) || isSquareOccupied(pawnPos)) {
            throw new OxonoException("Invalid pawn placement: " + pawnPos);
        }
    }

    /**
     * Validates the placement of a totem.
     *
     * @param position The position to place the totem.
     * @throws OxonoException if the totem placement is invalid.
     */
    private void validateTotemPlacement(Position position) {
        if (!isInBounds(position)) {
            throw new OxonoException("Invalid piece placement: " + position);
        }
        if (isSquareOccupied(position)) {
            throw new OxonoException("This position is occupied: " + position);
        }
    }

    /**
     * Checks if the placement of a pawn is valid.
     *
     * @param p The position to place the pawn.
     * @param totemPos The position of the totem.
     * @return True if the pawn placement is valid, false otherwise.
     */
    private boolean isPawnPlacementValid(Position p, Position totemPos) {
        if (!isInBounds(p) || !isInBounds(totemPos) || isSquareOccupied(p)) {
            return false;
        }
        Piece piece = getPiece(totemPos);
        if (!(piece instanceof Totem)) {
            return false;
        }
        return validPlacements(totemPos, false).contains(p);
    }

    /**
     * Checks if the move of a totem is valid.
     *
     * @param fromPos The current position of the totem.
     * @param toPos The position to move the totem to.
     * @return True if the totem move is valid, false otherwise.
     */
    private boolean isValidTotemMove(Position fromPos, Position toPos) {
        if (!isInBounds(fromPos) || !isInBounds(toPos)) {
            return false;
        }

        List<Position> validMoves = validPlacements(fromPos, true);
        return validMoves.contains(toPos);
    }

    /**
     * Retrieves the valid placements for a surrounded piece.
     *
     * @param p The position of the piece.
     * @param isTotem Whether the piece is a totem.
     * @return A list of valid placements for the piece.
     */
    private List<Position> getValidPlacementsForSurroundedPiece(Position p, boolean isTotem) {
        List<Position> validMoves = new ArrayList<>();

        if (isTotem) {
            for (Direction d : Direction.values()) {
                Position current = p;
                do {
                    current = new Position(current.row() + d.getRow(), current.col() + d.getCol());
                } while (isInBounds(current) && isSquareOccupied(current));

                if (isInBounds(current)) {
                    validMoves.add(current);
                }
            }
        }

        return validMoves.isEmpty() ? getAllEmptyPositions() : validMoves;
    }

    /**
     * Retrieves the valid placements for an unsurrounded piece.
     *
     * @param p The position of the piece.
     * @param isTotem Whether the piece is a totem.
     * @return A list of valid placements for the piece.
     */
    private List<Position> getValidPlacementsForUnsurroundedPiece(Position p, boolean isTotem) {
        List<Position> validMoves = new ArrayList<>();

        for (Direction d : Direction.values()) {
            if (isTotem) {
                addTotemMovesInDirection(validMoves, p, d);
            } else {
                addPawnMovesInDirection(validMoves, p, d);
            }
        }

        return validMoves.isEmpty() ? getAllEmptyPositions() : validMoves;
    }

    /**
     * Adds valid totem moves in the specified direction.
     *
     * @param moves The list of valid moves.
     * @param start The starting position.
     * @param d The direction to move.
     */
    private void addTotemMovesInDirection(List<Position> moves, Position start, Direction d) {
        Position next = new Position(start.row() + d.getRow(), start.col() + d.getCol());

        while (isInBounds(next) && !isSquareOccupied(next)) {
            moves.add(next);
            next = new Position(next.row() + d.getRow(), next.col() + d.getCol());
        }
    }

    /**
     * Adds valid pawn moves in the specified direction.
     *
     * @param moves The list of valid moves.
     * @param start The starting position.
     * @param d The direction to move.
     */
    private void addPawnMovesInDirection(List<Position> moves, Position start, Direction d) {
        Position newPos = new Position(start.row() + d.getRow(), start.col() + d.getCol());
        if (isInBounds(newPos) && isSquareEmpty(newPos)) {
            moves.add(newPos);
        }
    }

    /**
     * Checks if a line of pieces meets the win condition.
     *
     * @param pawnColor The color of the player.
     * @param mark The mark of the player.
     * @param p The position of the last move.
     * @param dir The direction to check.
     * @return True if the line meets the win condition, false otherwise.
     */
    private boolean checkLine(PawnColor pawnColor, Mark mark, Position p, Direction dir) {
        int colorCount = 1 + countInDirection(pawnColor, mark, p, dir, true);
        int markCount = 1 + countInDirection(pawnColor, mark, p, dir, false);

        Direction oppositeDir = dir.opposite();
        colorCount += countInDirection(pawnColor, mark, p, oppositeDir, true);
        markCount += countInDirection(pawnColor, mark, p, oppositeDir, false);

        return colorCount >= 4 || markCount >= 4;
    }

    /**
     * Counts the number of pieces in the specified direction.
     *
     * @param pawnColor The color of the player.
     * @param mark The mark of the player.
     * @param p The starting position.
     * @param dir The direction to count.
     * @param checkColor Whether to check the color of the pieces.
     * @return The number of pieces in the specified direction.
     */
    private int countInDirection(PawnColor pawnColor, Mark mark, Position p, Direction dir, boolean checkColor) {
        int count = 0;
        Position pos = new Position(p.row() + dir.getRow(), p.col() + dir.getCol());
        while (isInBounds(pos)) {
            Piece piece = getPiece(pos);
            if (!(piece instanceof Pawn pawn)) {
                break;
            }
            if (checkColor && pawn.getColor() == pawnColor ||
                    !checkColor && pawn.getMark() == mark) {
                count++;
            } else {
                break;
            }
            pos = new Position(pos.row() + dir.getRow(), pos.col() + dir.getCol());
        }

        return count;
    }

    /**
     * Checks if a square is surrounded by other pieces.
     *
     * @param p The position of the square.
     * @return True if the square is surrounded, false otherwise.
     */
    public boolean isSquareSurrounded(Position p) {
        for (Direction d : Direction.values()) {
            Position newPos = new Position(p.row() + d.getRow(), p.col() + d.getCol());
            if (isInBounds(newPos) && isSquareEmpty(newPos)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a position is within the bounds of the board.
     *
     * @param position The position to check.
     * @return True if the position is within bounds, false otherwise.
     */
    private boolean isInBounds(Position position) {
        return position.row() >= 0 && position.row() < size &&
                position.col() >= 0 && position.col() < size;
    }

    /**
     * Checks if a square is occupied by a piece.
     *
     * @param position The position of the square.
     * @return True if the square is occupied, false otherwise.
     */
    private boolean isSquareOccupied(Position position) {
        return board[position.row()][position.col()] != null;
    }

    /**
     * Checks if a square is empty.
     *
     * @param position The position of the square.
     * @return True if the square is empty, false otherwise.
     */
    private boolean isSquareEmpty(Position position) {
        return board[position.row()][position.col()] == null;
    }

    /**
     * Generates all possible moves for the specified player.
     *
     * @param player The player to generate moves for.
     * @return A list of all possible moves for the player.
     */
    public List<Move> generateAllMoves(Player player) {
        List<Move> allMoves = new ArrayList<>();
        for (Mark mark : Mark.values()) {
            if (!player.hasPawn(mark)) {
                continue;
            }
            Position totemPos = getTotemPosition(mark);
            Totem totem = (Totem) getPiece(totemPos);
            List<Position> validMoves = validPlacements(totemPos, true);
            removePiece(totemPos);
            for (Position validMove : validMoves) {
                placeTotem(totem, validMove);
                List<Position> validPlacements = validPlacements(validMove, false);
                for (Position validPlacement : validPlacements) {
                    Move move = new Move(mark, totemPos, validMove, validPlacement, player.getColor());
                    allMoves.add(move);
                }
                removePiece(validMove);
            }
            placeTotem(totem, totemPos);
        }
        return allMoves;
    }

    /**
     * Applies a move to the board.
     *
     * @param move The move to apply.
     * @param pawn The pawn to place.
     */
    public void applyMove(Move move, Pawn pawn) {
        Position totemPos = this.getTotemPosition(move.mark());
        Totem totem = (Totem) this.getPiece(totemPos);
        removePiece(totemPos);
        placeTotem(totem, move.to());
        this.setPiece(pawn, move.pawnPos());
    }

    /**
     * Undoes a move on the board.
     *
     * @param move The move to undo.
     * @param totem The totem to place back.
     */
    public void undoMove(Move move, Totem totem) {
        removePiece(move.to());
        removePiece(move.pawnPos());
        placeTotem(totem, move.from());
    }
}