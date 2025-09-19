package g63491.oxono.model.strategy;

import g63491.oxono.model.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class EvaluatorTest {
    private Bitboard bitboard;
    private Board board;

    private Pawn pinkX = new Pawn(Mark.X, PawnColor.PINK);
    private Pawn pinkO = new Pawn(Mark.O, PawnColor.PINK);
    private Pawn blackX = new Pawn(Mark.X, PawnColor.BLACK);
    private Pawn blackO = new Pawn(Mark.O, PawnColor.BLACK);

    @BeforeEach
    void setUp() {
        board = new Board(6);
        bitboard = new Bitboard();
    }

    @Test
    void evaluatePosition_GivenEmptyBoardAndPinkPlayer_ShouldReturnZero() {
        Player player = new Player(PawnColor.PINK, null);
        int score = BitboardEvaluator.evaluatePosition(bitboard, player);
        assertEquals(0, score);
    }

    @Test
    void evaluatePosition_GivenBoardWithPinkInCenter_ShouldReturnPositiveScore() {
        Player player = new Player(PawnColor.PINK, null);
        board.placePawnTest(pinkX, new Position(2, 2));
        board.placePawnTest(pinkX, new Position(3, 3));
        bitboard.syncBitboardWithBoard(board);
        int actual = BitboardEvaluator.evaluatePosition(bitboard, player);
        int expected = BoardEvaluator.evaluatePosition(board, player);

        assertEquals(expected, actual);
    }

    @Test
    void evaluatePosition_GivenBoardWithBlackInCenter_ShouldReturnNegativeScore() {
        Player player = new Player(PawnColor.PINK, null);
        board.placePawnTest(blackX, new Position(2, 2));
        board.placePawnTest(blackX, new Position(3, 3));
        bitboard.syncBitboardWithBoard(board);

        int actual = BitboardEvaluator.evaluatePosition(bitboard, player);
        int expected = BoardEvaluator.evaluatePosition(board, player);
        assertEquals(expected, actual);
    }

    @Test
    void evaluatePosition_GivenBoardWithPinkInRow_ShouldReturnPositiveScore() {
        Player player = new Player(PawnColor.PINK, null);
        board.placePawnTest(pinkX, new Position(0, 0));
        board.placePawnTest(pinkX, new Position(0, 1));
        board.placePawnTest(pinkX, new Position(0, 2));
        bitboard.syncBitboardWithBoard(board);

        int actual = BitboardEvaluator.evaluatePosition(bitboard, player);
        int expected = BoardEvaluator.evaluatePosition(board, player);
        assertEquals(expected, actual);
    }

    @Test
    void evaluatePosition_GivenBoardWithBlackInRow_ShouldReturnNegativeScore() {
        Player player = new Player(PawnColor.PINK, null);
        board.placePawnTest(blackX, new Position(0, 0));
        board.placePawnTest(blackX, new Position(0, 1));
        bitboard.syncBitboardWithBoard(board);

        int actual = BitboardEvaluator.evaluatePosition(bitboard, player);
        int expected = BoardEvaluator.evaluatePosition(board, player);
        assertEquals(expected, actual);

    }

    @Test
    void evaluatePosition_GivenRandomBoard1_ShouldReturnCorrectScore() {
        Player player = new Player(PawnColor.PINK, null);
        board.placePawnTest(pinkX, new Position(3, 0));
        board.placePawnTest(blackO, new Position(2, 4));
        bitboard.syncBitboardWithBoard(board);
        bitboard.printBitboard();

        int actual = BitboardEvaluator.evaluatePosition(bitboard, player);
        int expected = BoardEvaluator.evaluatePosition(board, player);
        assertEquals(expected, actual);
    }

}
