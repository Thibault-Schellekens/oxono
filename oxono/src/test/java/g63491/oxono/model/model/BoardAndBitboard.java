package g63491.oxono.model.model;

import g63491.oxono.model.strategy.BitboardEvaluator;
import g63491.oxono.model.strategy.BoardEvaluator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BoardAndBitboard {
    private Board board;
    private Bitboard bitboard;

    @BeforeEach
    void setUp() {
        board = new Board(6);
        bitboard = new Bitboard();
    }

    private Position randomPos() {
        int x = new Random().nextInt(6);
        int y = new Random().nextInt(6);
        return new Position(x, y);
    }

    private void compareBoards() {
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                Position pos = new Position(i, j);
                Piece piece1 = board.getPiece(pos);
                Piece piece2 = bitboard.getPiece(pos);
                if (piece1 instanceof Totem) {
                    assertEquals(piece1.getMark(), piece2.getMark());
                } else if (piece1 instanceof Pawn) {
                    assertEquals(piece1.getMark(), piece2.getMark());
                    assertEquals(((Pawn) piece1).getColor(), ((Pawn) piece2).getColor());
                } else {
                    assertNull(piece2);
                    assertNull(piece1);
                }
            }
        }
    }

    public void displayBoard() {
        int size = board.getSize();
        for (int row = 0; row < size; row++) {
            System.out.println("+---".repeat(size) + "+");
            for (int col = 0; col < size; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.getPiece(pos);
                if (piece != null) {
                    System.out.print("| " + piece + " ");
                } else {
                    System.out.print("|   ");
                }
            }
            System.out.println("|");
        }
        System.out.println("+---".repeat(size) + "+");
    }

    @Test
    void testRandomBoard() {
        for (int i = 0; i < 100_000; i++) {
            for (int j = 0; j < 20; j++) {
                Position randomPos = randomPos();
                if (board.getPiece(randomPos) != null) {
                    continue;
                }
                boolean isX = new Random().nextBoolean();
                boolean isPink = new Random().nextBoolean();
                board.placePawnTest(new Pawn(isX ? Mark.X : Mark.O, isPink ? PawnColor.PINK : PawnColor.BLACK), randomPos);
                bitboard.placePawn(isPink, isX, randomPos.row(), randomPos.col());
                boolean expected = board.checkWin(isX ? Mark.X : Mark.O, isPink ? PawnColor.PINK : PawnColor.BLACK, randomPos);
                boolean actual = bitboard.checkAlignment(true, true) || bitboard.checkAlignment(true, false) || bitboard.checkAlignment(false, true) || bitboard.checkAlignment(false, false);
                if (expected != actual) {
                    System.out.println("expected: " + expected);
                    System.out.println("actual: " + actual);
                    System.out.println(randomPos);
                    System.out.println(isX);
                    System.out.println(isPink);
                    displayBoard();
                    bitboard.printBitboard();
                    System.out.println("c'est la merde ici");
                }
                assertEquals(expected, actual);
                if (expected) {
                    break;
                }
            }
            compareBoards();
            board = new Board(6);
            bitboard = new Bitboard();
        }
    }

    @Test
    void testRandomBoard_evaluator() {
        Player p = new Player(PawnColor.PINK, null);
        Player b = new Player(PawnColor.BLACK, null);
        for (int i = 0; i < 100_000; i++) {
            for (int j = 0; j < 20; j++) {
                Position randomPos = randomPos();
                if (board.getPiece(randomPos) != null) {
                    continue;
                }
                boolean isX = new Random().nextBoolean();
                boolean isPink = new Random().nextBoolean();
                board.placePawnTest(new Pawn(isX ? Mark.X : Mark.O, isPink ? PawnColor.PINK : PawnColor.BLACK), randomPos);
                bitboard.placePawn(isPink, isX, randomPos.row(), randomPos.col());
                if (bitboard.checkAlignment(isPink, isX)) {
                    break;
                }
                int expected = BoardEvaluator.evaluatePosition(board, p);
                int actual = BitboardEvaluator.evaluatePosition(bitboard, p);

                int expectedBlack = BoardEvaluator.evaluatePosition(board, b);
                int actualBlack = BitboardEvaluator.evaluatePosition(bitboard, b);
                assertEquals(expected, actual);
                assertEquals(expectedBlack, actualBlack);
            }
            compareBoards();
            board = new Board(6);
            bitboard = new Bitboard();
        }
    }

    @Test
    void checkWin_specificPosition_1() {
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(2, 1));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(2, 4));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(3, 1));

        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(2, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(3, 4));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(3, 5));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(5, 3));

        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(2, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(4, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(4, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(5, 5));

        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(0, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(1, 0));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(1, 1));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(1, 3));
        displayBoard();

        assertTrue(board.checkWin(Mark.X, PawnColor.BLACK, new Position(3, 2)));
        assertTrue(board.checkWin(Mark.X, PawnColor.BLACK, new Position(3, 3)));
        assertTrue(board.checkWin(Mark.X, PawnColor.PINK, new Position(3, 4)));
        assertTrue(board.checkWin(Mark.X, PawnColor.PINK, new Position(3, 5)));
    }

    @Test
    void checkWin_specificPosition_2() {
        bitboard.placePawn(true, false, 0, 3);
        bitboard.placePawn(false, false, 0, 5);
        bitboard.placePawn(true, true, 1, 0);
        bitboard.placePawn(false, false, 1, 3);
        bitboard.placePawn(true, false, 1, 5);
        bitboard.placePawn(true, false, 2, 1);
        bitboard.placePawn(false, true, 2, 2);
        bitboard.placePawn(true, true, 2, 3);
        bitboard.placePawn(false, false, 2, 4);
        bitboard.placePawn(false, false, 3, 1);
        bitboard.placePawn(false, true, 3, 3);
        bitboard.placePawn(false, true, 3, 4);
        bitboard.placePawn(false, false, 4, 1);
        bitboard.placePawn(true, false, 5, 1);
        bitboard.placePawn(true, true, 5, 2);
        bitboard.placePawn(true, true, 5, 4);
        bitboard.placePawn(true, true, 5, 5);
        bitboard.printBitboard();

        assertTrue(bitboard.checkAlignment(true, false));
    }

}
