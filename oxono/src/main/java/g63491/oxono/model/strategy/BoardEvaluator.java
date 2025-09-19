package g63491.oxono.model.strategy;

import g63491.oxono.model.model.*;

/**
 * Class responsible for evaluating the board position in the Oxono game.
 */
public class BoardEvaluator {

    /**
     * Evaluates the position on the board for the given player.
     *
     * @param board The board representing the game state.
     * @param player The player for whom the position is being evaluated.
     * @return The score representing the evaluation of the position.
     */
    public static int evaluatePosition(Board board, Player player) {
        int score = 0;
        int rows = board.getSize();
        int cols = board.getSize();
        Piece[] window = new Piece[4];

        // Evaluate rows
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col <= cols - 4; col++) {
                for (int i = 0; i < 4; i++) {
                    window[i] = board.getPiece(new Position(row, col + i));
                }
                score += evaluateWindow(window, player.getColor());
            }
        }

        // Evaluate columns
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row <= rows - 4; row++) {
                for (int i = 0; i < 4; i++) {
                    window[i] = board.getPiece(new Position(row + i, col));
                }
                score += evaluateWindow(window, player.getColor());
            }
        }

        // Evaluate center
        score += evaluateCenter(board, player);

        return score;
    }

    /**
     * Evaluates the center positions on the board.
     *
     * @param board The board representing the game state.
     * @param player The player for whom the center positions are being evaluated.
     * @return The score representing the evaluation of the center positions.
     */
    private static int evaluateCenter(Board board, Player player) {
        int rows = board.getSize();
        int cols = board.getSize();

        int centerStartRow = rows / 3;
        int centerEndRow = (rows * 2) / 4;
        int centerStartCol = cols / 3;
        int centerEndCol = (cols * 2) / 4;

        int score = 0;

        for (int row = centerStartRow; row <= centerEndRow; row++) {
            for (int col = centerStartCol; col <= centerEndCol; col++) {
                Piece piece = board.getPiece(new Position(row, col));
                if (piece instanceof Pawn pawn) {
                    if (pawn.getColor() == player.getColor()) {
                        score += 3;
                    } else {
                        score -= 3;
                    }
                }
            }
        }

        return score;
    }

    /**
     * Evaluates a window of 4 consecutive positions on the board.
     *
     * @param window The array of pieces representing the window.
     * @param pawnColor The color of the player's pawns.
     * @return The score representing the evaluation of the window.
     */
    private static int evaluateWindow(Piece[] window, PawnColor pawnColor) {
        int score = 0;
        int playerPawns = 0;
        int opponentPawns = 0;
        int emptySpaces = 0;
        int totemSpace = 0;

        for (Piece piece : window) {
            if (piece == null) {
                emptySpaces++;
            } else if (piece instanceof Totem) {
                totemSpace++;
            } else if (piece instanceof Pawn pawn) {
                if (pawn.getColor() == pawnColor) {
                    playerPawns++;
                } else {
                    opponentPawns++;
                }
            }
        }
        if (playerPawns == 3 && emptySpaces == 1) {
            score += 10;
        } else if (playerPawns == 2 && emptySpaces == 2) {
            score += 5;
        }
        if (opponentPawns == 3 && emptySpaces == 1) {
            score -= 8;
        } else if (opponentPawns == 2 && emptySpaces == 2) {
            score -= 3;
        }
        score -= totemSpace;
        return score;
    }
}