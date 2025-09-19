package g63491.oxono.model.model;

import g63491.oxono.model.exception.OxonoException;
import g63491.oxono.model.strategy.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * Class representing the bitboard for the game.
 * Manages the bitboard representation of the game state.
 */
public class Bitboard {
    private long pinkXBitboard;
    private long pinkOBitboard;
    private long blackXBitboard;
    private long blackOBitboard;
    private long totemXBitBoard;
    private long totemOBitBoard;

    private final int size;

    /**
     * Constructs a Bitboard with the default size of 6.
     */
    public Bitboard() {
        this.size = 6;
        this.pinkXBitboard = 0L;
        this.pinkOBitboard = 0L;
        this.blackXBitboard = 0L;
        this.blackOBitboard = 0L;
        this.totemXBitBoard = 0L;
        this.totemOBitBoard = 0L;
    }

    /**
     * Retrieves the piece at the specified position.
     *
     * @param position The position on the board.
     * @return The piece at the specified position.
     * @throws OxonoException if the position is out of bounds.
     */
    public Piece getPiece(Position position) {
        int row = position.row();
        int col = position.col();

        if (row < 0 || row >= size || col < 0 || col >= size) {
            throw new OxonoException("Position out of bounds: " + position);
        }

        int pos = row * size + col;
        long mask = 1L << pos;

        if ((mask & totemOBitBoard) != 0) {
            return new Totem(Mark.O);
        } else if ((mask & totemXBitBoard) != 0) {
            return new Totem(Mark.X);
        } else if ((mask & pinkXBitboard) != 0) {
            return new Pawn(Mark.X, PawnColor.PINK);
        } else if ((mask & pinkOBitboard) != 0) {
            return new Pawn(Mark.O, PawnColor.PINK);
        } else if ((mask & blackXBitboard) != 0) {
            return new Pawn(Mark.X, PawnColor.BLACK);
        } else if ((mask & blackOBitboard) != 0) {
            return new Pawn(Mark.O, PawnColor.BLACK);
        }
        return null;
    }

    /**
     * Constructs a Bitboard from the given Board.
     *
     * @param board The board to initialize the bitboard from.
     */
    public Bitboard(Board board) {
        this.size = board.getSize();
        syncBitboardWithBoard(board);
    }

    /**
     * Retrieves the size of the bitboard.
     *
     * @return The size of the bitboard.
     */
    public int getSize() {
        return size;
    }

    /**
     * Retrieves the bitboard for the specified color.
     *
     * @param isPink True for pink, false for black.
     * @return The bitboard for the specified color.
     */
    public long getColorBitboard(boolean isPink) {
        return isPink ? (pinkXBitboard | pinkOBitboard) : (blackXBitboard | blackOBitboard);
    }

    /**
     * Retrieves the bitboard for the specified mark.
     *
     * @param isX True for X, false for O.
     * @return The bitboard for the specified mark.
     */
    public long getMarkBitboard(boolean isX) {
        return isX ? (pinkXBitboard | blackXBitboard) : (pinkOBitboard | blackOBitboard);
    }

    /**
     * Retrieves the bitboard for the specified totem.
     *
     * @param isX True for X, false for O.
     * @return The bitboard for the specified totem.
     */
    public long getTotemBitboard(boolean isX) {
        return isX ? totemXBitBoard : totemOBitBoard;
    }

    /**
     * Places a pawn on the bitboard.
     *
     * @param isPink True for pink, false for black.
     * @param isX    True for X, false for O.
     * @param row    The row to place the pawn.
     * @param col    The column to place the pawn.
     */
    public void placePawn(boolean isPink, boolean isX, int row, int col) {
        int bit = row * size + col;
        long mask = 1L << bit;

        if (isPink) {
            if (isX) {
                pinkXBitboard |= mask;
            } else {
                pinkOBitboard |= mask;
            }
        } else {
            if (isX) {
                blackXBitboard |= mask;
            } else {
                blackOBitboard |= mask;
            }
        }
    }

    /**
     * Places a totem on the bitboard.
     *
     * @param isX True for X, false for O.
     * @param row The row to place the totem.
     * @param col The column to place the totem.
     */
    public void placeTotem(boolean isX, int row, int col) {
        int bit = row * size + col;
        long mask = 1L << bit;
        if (isX) {
            totemXBitBoard |= mask;
        } else {
            totemOBitBoard |= mask;
        }
    }

    /**
     * Removes a piece from the bitboard.
     *
     * @param row The row of the piece to remove.
     * @param col The column of the piece to remove.
     */
    public void remove(int row, int col) {
        int bit = row * size + col;
        long mask = ~(1L << bit);

        pinkXBitboard &= mask;
        pinkOBitboard &= mask;
        blackXBitboard &= mask;
        blackOBitboard &= mask;
        totemXBitBoard &= mask;
        totemOBitBoard &= mask;
    }

    /**
     * Checks if there is an alignment of four pieces for the specified color and mark.
     *
     * @param isPink True for pink, false for black.
     * @param isX    True for X, false for O.
     * @return True if there is an alignment, false otherwise.
     */
    public boolean checkAlignment(boolean isPink, boolean isX) {
        long colorBoard = getColorBitboard(isPink);
        long markBoard = getMarkBitboard(isX);

        // Vérification horizontale ligne par ligne
        for (int row = 0; row < size; row++) {
            long rowMask = getRowMask(row);
            long y = (colorBoard & rowMask);
            long x = (markBoard & rowMask);

            // Vérifie des alignements horizontaux sur la ligne
            if (((y & (y >> 1) & (y >> 2) & (y >> 3)) != 0) ||
                    ((x & (x >> 1) & (x >> 2) & (x >> 3)) != 0)) {
                return true;
            }
        }

        // Vérification verticale
        long y = colorBoard & (colorBoard >> size);
        long x = markBoard & (markBoard >> size);

        if ((y & (y >> 2 * size)) != 0 ||
                (x & (x >> 2 * size)) != 0) {
            return true;
        }

        return false;
    }

    /**
     * Retrieves the row mask for the specified row.
     *
     * @param row The row to retrieve the mask for.
     * @return The row mask.
     */
    private long getRowMask(int row) {
        int start = row * size;
        return ((1L << size) - 1) << start;
    }

    /**
     * Synchronizes the bitboard with the given board.
     *
     * @param board The board to synchronize with.
     */
    public void syncBitboardWithBoard(Board board) {
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPiece(new Position(row, col));
                if (piece instanceof Pawn pawn) {
                    boolean isPink = pawn.getColor() == PawnColor.PINK;
                    boolean isX = pawn.getMark() == Mark.X;
                    placePawn(isPink, isX, row, col);
                } else if (piece instanceof Totem totem) {
                    boolean isX = totem.getMark() == Mark.X;
                    placeTotem(isX, row, col);
                } else {
                    remove(row, col);
                }
            }
        }
    }

    /**
     * Applies a move to the bitboard.
     *
     * @param move The move to apply.
     */
    public void applyMove(Move move) {
        boolean isPink = move.color() == PawnColor.PINK;
        boolean isX = move.mark() == Mark.X;
        remove(move.from().row(), move.from().col());
        placePawn(isPink, isX, move.pawnPos().row(), move.pawnPos().col());
        placeTotem(isX, move.to().row(), move.to().col());
    }

    /**
     * Undoes a move on the bitboard.
     *
     * @param move The move to undo.
     */
    public void undoMove(Move move) {
        boolean isX = move.mark() == Mark.X;
        remove(move.pawnPos().row(), move.pawnPos().col());
        remove(move.to().row(), move.to().col());
        placeTotem(isX, move.from().row(), move.from().col());
    }

    /**
     * Generates all possible moves for the specified player.
     *
     * @param player The player to generate moves for.
     * @return A list of all possible moves for the player.
     */
    public List<Move> generateAllMoves(Player player) {
        List<Move> allMoves = new ArrayList<>();
        long playerBoard = getColorBitboard(player.getColor() == PawnColor.PINK);
        long opponentBoard = getColorBitboard(player.getColor() != PawnColor.PINK);
        long totemBitboard = totemXBitBoard | totemOBitBoard;

        for (Mark mark : Mark.values()) {
            if (!player.hasPawn(mark)) {
                continue;
            }
            boolean isX = mark == Mark.X;
            long totemBit = (isX) ? totemXBitBoard : totemOBitBoard;

            int totemPos = Long.numberOfTrailingZeros(totemBit);
            List<Integer> totemMoves = validPlacements(totemPos, true, playerBoard, opponentBoard, totemBitboard);
            remove(totemPos / size, totemPos % size);
            for (int newTotemPos : totemMoves) {
                placeTotem(isX, newTotemPos / size, newTotemPos % size);
                long tempTotemBoard = totemXBitBoard | totemOBitBoard;
                List<Integer> pawnPlacements = validPlacements(newTotemPos, false, playerBoard, opponentBoard, tempTotemBoard);

                for (int pawnPos : pawnPlacements) {
                    Move move = new Move(mark,
                            new Position(totemPos / size, totemPos % size),
                            new Position(newTotemPos / size, newTotemPos % size),
                            new Position(pawnPos / size, pawnPos % size), player.getColor());
                    allMoves.add(move);
                }
                remove(newTotemPos / size, newTotemPos % size);
            }
            placeTotem(isX, totemPos / size, totemPos % size);
        }
        return allMoves;
    }

    /**
     * Counts the number of valid totem placements for the specified mark.
     *
     * @param mark The mark to count placements for.
     * @return The number of valid totem placements.
     */
    public int countTotemPlacements(Mark mark) {
        int totemPos = Long.numberOfTrailingZeros(getTotemBitboard(mark == Mark.X));
        return validPlacements(totemPos, true, getColorBitboard(true), getColorBitboard(false), totemXBitBoard | totemOBitBoard).size();
    }

    /**
     * Retrieves the valid placements for a piece at the specified position.
     *
     * @param pos           The position of the piece.
     * @param isTotem       Whether the piece is a totem.
     * @param playerBoard   The bitboard of the player's pieces.
     * @param opponentBoard The bitboard of the opponent's pieces.
     * @param totemBoard    The bitboard of the totems.
     * @return A list of valid placements for the piece.
     */
    private List<Integer> validPlacements(int pos, boolean isTotem, long playerBoard, long opponentBoard, long totemBoard) {
        return isSurrounded(pos) ? getPositionsIfSurrounded(pos, isTotem) :
                getPositionIfNotSurrounded(pos, isTotem, playerBoard, opponentBoard, totemBoard);
    }

    /**
     * Retrieves the valid placements for an unsurrounded piece.
     *
     * @param pos           The position of the piece.
     * @param isTotem       Whether the piece is a totem.
     * @param playerBoard   The bitboard of the player's pieces.
     * @param opponentBoard The bitboard of the opponent's pieces.
     * @param totemBoard    The bitboard of the totems.
     * @return A list of valid placements for the piece.
     */
    private List<Integer> getPositionIfNotSurrounded(int pos, boolean isTotem, long playerBoard, long opponentBoard, long totemBoard) {
        List<Integer> validPositions = new ArrayList<>();
        int[] directions = {-1, 1, -size, size};
        for (int dir : directions) {
            int currentPos = pos;
            while (true) {
                int newPos = currentPos + dir;

                if (!isInBounds(newPos, currentPos)) {
                    break;
                }

                long mask = 1L << newPos;

                if ((playerBoard & mask) != 0 || (opponentBoard & mask) != 0 || (totemBoard & mask) != 0) {
                    break;
                }
                validPositions.add(newPos);
                if (!isTotem) {
                    break;
                }

                currentPos = newPos;
            }
        }
        return validPositions;
    }

    /**
     * Retrieves the valid placements for a surrounded piece.
     *
     * @param pos     The position of the piece.
     * @param isTotem Whether the piece is a totem.
     * @return A list of valid placements for the piece.
     */
    public List<Integer> getPositionsIfSurrounded(int pos, boolean isTotem) {
        long occupiedBitboard = pinkXBitboard | pinkOBitboard | blackXBitboard | blackOBitboard | totemXBitBoard | totemOBitBoard;
        List<Integer> emptyPositions = new ArrayList<>();

        // Recherche vers la gauche
        if (isTotem) {
            for (int i = pos - 1; i >= (pos / size) * size; i--) {
                if ((occupiedBitboard & (1L << i)) == 0) {
                    emptyPositions.add(i);
                    break;
                }
            }

            // Recherche vers la droite
            for (int i = pos + 1; i < (pos / size + 1) * size; i++) {
                if ((occupiedBitboard & (1L << i)) == 0) {
                    emptyPositions.add(i);
                    break;
                }
            }

            // Recherche vers le haut
            for (int i = pos - size; i >= 0; i -= size) {
                if ((occupiedBitboard & (1L << i)) == 0) {
                    emptyPositions.add(i);
                    break;
                }
            }

            // Recherche vers le bas
            for (int i = pos + size; i < size * size; i += size) {
                if ((occupiedBitboard & (1L << i)) == 0) {
                    emptyPositions.add(i);
                    break;
                }
            }
        }

        if (emptyPositions.isEmpty()) {
            for (int i = 0; i < size * size; i++) {
                if ((occupiedBitboard & (1L << i)) == 0) {
                    emptyPositions.add(i);
                }
            }
        }

        return emptyPositions;
    }

    /**
     * Checks if a position is within the bounds of the bitboard.
     *
     * @param pos     The position to check.
     * @param fromPos The starting position.
     * @return True if the position is within bounds, false otherwise.
     */
    private boolean isInBounds(int pos, int fromPos) {
        if (pos < 0 || pos >= size * size) {
            return false;
        }
        return Math.abs(pos % size - fromPos % size) <= 1;
    }

    /**
     * Checks if a position is surrounded by other pieces.
     *
     * @param pos The position to check.
     * @return True if the position is surrounded, false otherwise.
     */
    public boolean isSurrounded(int pos) {
        if (pos < 0 || pos > size * size) {
            return true;
        }

        long occupiedBitboard = pinkXBitboard | pinkOBitboard | blackXBitboard | blackOBitboard | totemXBitBoard | totemOBitBoard;

        //Au dessus
        if (pos / size != 0 && (occupiedBitboard & (1L << (pos - size))) == 0) {
            return false;
        }
        //En dessous
        if (pos < (size - 1) * size && (occupiedBitboard & (1L << (pos + size))) == 0) {
            return false;
        }
        //à gauche
        if (pos % size != 0 && (occupiedBitboard & (1L << (pos - 1))) == 0) {
            return false;
        }
        //à droite
        if ((pos + 1) % size != 0 && (occupiedBitboard & (1L << (pos + 1))) == 0) {
            return false;
        }

        return true;
    }

/**
 * Prints the bitboard to the console.
 * Each piece is represented by a specific character:
 * 'P' for pink X, 'p' for pink O, 'B' for black X, 'b' for black O,
 * 'T' for totem X, 't' for totem O, and '.' for an empty square.
 */
public void printBitboard() {
    for (int row = 0; row < size; row++) {
        for (int col = 0; col < size; col++) {
            int bitIndex = row * size + col;
            char symbol = '.';

            if ((pinkXBitboard & (1L << bitIndex)) != 0) {
                symbol = 'P';
            } else if ((pinkOBitboard & (1L << bitIndex)) != 0) {
                symbol = 'p';
            } else if ((blackXBitboard & (1L << bitIndex)) != 0) {
                symbol = 'B';
            } else if ((blackOBitboard & (1L << bitIndex)) != 0) {
                symbol = 'b';
            } else if ((totemXBitBoard & (1L << bitIndex)) != 0) {
                symbol = 'T';
            } else if ((totemOBitBoard & (1L << bitIndex)) != 0) {
                symbol = 't';
            }
            System.out.print(symbol + " ");
        }
        System.out.println();
    }
    System.out.println();
}

/**
 * Counts the number of set bits (1s) in the given long value.
 *
 * @param n The long value to count the bits in.
 * @return The number of set bits in the given long value.
 */
public static int countBits(long n) {
    return Long.bitCount(n);
}

}