package g63491.oxono.model.strategy;

import g63491.oxono.model.model.*;
import java.util.List;

/**
 * Class implementing the Negamax algorithm for the Oxono game.
 */
public class NegamaxStrategy implements PlayerStrategy {

    private static final int WIN_SCORE = 10000;
    private int recursive_calls;
    private Player pink;
    private Player black;

    /**
     * Constructs a NegamaxStrategy instance with the specified players.
     *
     * @param pink The player with the pink pawns.
     * @param black The player with the black pawns.
     */
    public NegamaxStrategy(Player pink, Player black) {
        this.pink = pink;
        this.black = black;
        this.recursive_calls = 0;
    }

    /**
     * Returns the number of recursive calls made by the algorithm.
     *
     * @return The number of recursive calls.
     */
    public int getRecursive_calls() {
        return recursive_calls;
    }

    /**
     * Chooses the best action for the given player based on the current board state.
     *
     * @param board The current state of the game board.
     * @param player The player making the move.
     * @return The best move chosen by the algorithm.
     */
    @Override
    public Move chooseAction(Board board, Player player) {
        int depth = 4;
        return getBestMove(board, player, depth);
    }

    /**
     * Determines the best move for the given player using the Negamax algorithm.
     *
     * @param board The current state of the game board.
     * @param player The player making the move.
     * @param depth The depth of the search tree.
     * @return The best move found.
     */
    private Move getBestMove(Board board, Player player, int depth) {
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = null;
        List<Move> possibleMoves = board.generateAllMoves(player);
        Player opponent = (player.getColor() == PawnColor.PINK) ? black : pink;
        MoveSorter.orderMoves(possibleMoves);
        for (Move move : possibleMoves) {
            Pawn pawn = player.getPawn(move.mark()).get();
            Totem totem = (Totem) board.getPiece(board.getTotemPosition(move.mark()));

            board.applyMove(move, pawn);
            player.removePawn(pawn);

            int score = -negamax(board, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, opponent, move);

            board.undoMove(move, totem);
            player.add(pawn);

            if (score >= bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    /**
     * Negamax algorithm with alpha-beta pruning to evaluate the best move.
     *
     * @param board The current state of the game board.
     * @param depth The depth of the search tree.
     * @param alpha The alpha value for alpha-beta pruning.
     * @param beta The beta value for alpha-beta pruning.
     * @param player The player making the move.
     * @param lastMove The last move made.
     * @return The score of the best move found.
     */
    private int negamax(Board board, int depth, int alpha, int beta, Player player, Move lastMove) {
        recursive_calls++;

        if (board.checkWin(lastMove.mark(), lastMove.color(), lastMove.pawnPos())) {
            return -WIN_SCORE * (depth + 1);
        }

        if (player.remainingCount() == 0) {
            return 0;
        }

        if (depth == 0) {
            return BoardEvaluator.evaluatePosition(board, player);
        }

        Player opponent = (player.getColor() == PawnColor.PINK) ? black : pink;
        int maxScore = Integer.MIN_VALUE;
        List<Move> possibleMoves = board.generateAllMoves(player);
        MoveSorter.orderMoves(possibleMoves);
        for (Move move : possibleMoves) {
            Pawn pawn = player.getPawn(move.mark()).get();
            Totem totem = (Totem) board.getPiece(board.getTotemPosition(move.mark()));

            board.applyMove(move, pawn);
            player.removePawn(pawn);
            int score = -negamax(board, depth - 1, -beta, -alpha, opponent, move);

            board.undoMove(move, totem);
            player.add(pawn);
            if (score > maxScore) {
                maxScore = score;
            }

            alpha = Math.max(alpha, score);
            if (alpha >= beta) {
                break;
            }
        }

        return maxScore;
    }
}