package g63491.oxono.model.strategy;

import g63491.oxono.model.model.*;

/**
 * Class responsible for evaluating the position on the Bitboard.
 */
public class BitboardEvaluator {

    /**
     * Evaluates the position on the Bitboard for the given player.
     *
     * @param board The Bitboard representing the game state.
     * @param player The player for whom the position is being evaluated.
     * @return The score representing the evaluation of the position.
     */
    public static int evaluatePosition(Bitboard board, Player player) {
        int score = 0;

        boolean isPink = player.getColor() == PawnColor.PINK;
        long playerColorBoard = board.getColorBitboard(isPink);
        long opponentColorBoard = board.getColorBitboard(!isPink);
        long totemBoard = board.getTotemBitboard(isPink) | board.getTotemBitboard(!isPink);

        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col <= board.getSize() - 4; col++) {
                long windowMask = createWindowMask(row, col, 1, board.getSize());
                score += evaluateWindow(windowMask, playerColorBoard, opponentColorBoard, totemBoard);
            }
        }

        for (int col = 0; col < board.getSize(); col++) {
            for (int row = 0; row <= board.getSize() - 4; row++) {
                long windowMask = createWindowMask(row, col, board.getSize(), board.getSize());
                score += evaluateWindow(windowMask, playerColorBoard, opponentColorBoard, totemBoard);
            }
        }

        score += evaluateCenter(board, playerColorBoard, opponentColorBoard);

        return score;
    }

    /**
     * Creates a mask for a window of 4 consecutive positions on the Bitboard.
     *
     * @param startRow The starting row of the window.
     * @param startCol The starting column of the window.
     * @param shift The shift value to move to the next position in the window.
     * @param size The size of the Bitboard.
     * @return The mask representing the window.
     */
    private static long createWindowMask(int startRow, int startCol, int shift, int size) {
        long mask = 0L;
        int pos = startRow * size + startCol;
        for (int i = 0; i < 4; i++) {
            mask |= 1L << (pos + shift * i);
        }
        return mask;
    }

    /**
     * Evaluates a window of 4 consecutive positions on the Bitboard.
     *
     * @param windowMask The mask representing the window.
     * @param playerColorBoard The Bitboard representing the player's pieces.
     * @param opponentColorBoard The Bitboard representing the opponent's pieces.
     * @param totemBoard The Bitboard representing the totems.
     * @return The score representing the evaluation of the window.
     */
    private static int evaluateWindow(long windowMask, long playerColorBoard, long opponentColorBoard, long totemBoard) {
        int score = 0;

        int playerPawns = Bitboard.countBits(playerColorBoard & windowMask);
        int opponentPawns = Bitboard.countBits(opponentColorBoard & windowMask);
        int totems = Bitboard.countBits(totemBoard & windowMask);
        int emptySpace = 4 - (playerPawns + opponentPawns + totems);

        if (playerPawns == 3 && emptySpace == 1) {
            score += 10;
        } else if (playerPawns == 2 && emptySpace == 2) {
            score += 5;
        }

        if (opponentPawns == 3 && emptySpace == 1) {
            score -= 8;
        } else if (opponentPawns == 2 && emptySpace == 2) {
            score -= 3;
        }

        score -= totems;

        return score;
    }

    /**
     * Evaluates the center positions on the Bitboard.
     *
     * @param board The Bitboard representing the game state.
     * @param playerColorBoard The Bitboard representing the player's pieces.
     * @param opponentColorBoard The Bitboard representing the opponent's pieces.
     * @return The score representing the evaluation of the center positions.
     */
    private static int evaluateCenter(Bitboard board, long playerColorBoard, long opponentColorBoard) {
        int score = 0;

        int centerStartRow = board.getSize() / 3;
        int centerEndRow = (board.getSize() * 2) / 4;
        int centerStartCol = board.getSize() / 3;
        int centerEndCol = (board.getSize() * 2) / 4;

        long centerMask = 0L;
        for (int row = centerStartRow; row <= centerEndRow; row++) {
            for (int col = centerStartCol; col <= centerEndCol; col++) {
                centerMask |= 1L << (row * board.getSize() + col);
            }
        }

        int playerCenterPieces = Long.bitCount(playerColorBoard & centerMask);
        int opponentCenterPieces = Long.bitCount(opponentColorBoard & centerMask);

        score += playerCenterPieces * 3;
        score -= opponentCenterPieces * 3;

        return score;
    }

}