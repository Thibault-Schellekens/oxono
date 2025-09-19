package g63491.oxono.model.model;

import g63491.oxono.model.exception.OxonoException;
import g63491.oxono.model.strategy.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;
    private static final int BOARD_SIZE = 6;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE);
    }

    @Test
    void testInvalidPlaceOut() {
        Position invalidPos = new Position(6, 6);
        Pawn pawn = new Pawn(Mark.O, PawnColor.PINK);
        assertThrows(OxonoException.class,
                () -> board.placePawnTest(pawn, invalidPos));
    }

    @Test
    void testInvalidPlaceOccupied() {
        Position pos = new Position(0, 0);
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), pos);
        assertThrows(OxonoException.class,
                () -> board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), pos));
    }

    @Test
    void testValidPlacement() {
        Position pos = new Position(0, 0);
        Pawn piece = new Pawn(Mark.O, PawnColor.PINK);
        board.placePawnTest(piece, pos);
        assertEquals(piece, board.getPiece(pos));
    }

    @Test
    void testNoWin() {
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 1));
        assertFalse(board.checkWin(Mark.X, PawnColor.PINK, new Position(0, 1)));
    }

    @Test
    void testHorizontalWinByColor() {
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 3));
        assertTrue(board.checkWin(Mark.X, PawnColor.PINK, new Position(0, 3)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertTrue(bitboard.checkAlignment(true, true));
    }

    @Test
    void testVerticalWinByMark() {
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(1, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(2, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 0));
        assertTrue(board.checkWin(Mark.X, PawnColor.BLACK, new Position(3, 0)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertTrue(bitboard.checkAlignment(false, true));
    }

    @Test
    void testNoWinWithTotem() {
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(0, 0));
        board.placeTotem(new Totem(Mark.O), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(0, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 3));
        assertFalse(board.checkWin(Mark.O, PawnColor.PINK, new Position(0, 3)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertFalse(bitboard.checkAlignment(false, true));
    }

    @Test
    void testNoWinOverTotem() {
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 0));
        board.placeTotem(new Totem(Mark.O), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(0, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(0, 3));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 4));
        assertFalse(board.checkWin(Mark.O, PawnColor.PINK, new Position(0, 4)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertFalse(bitboard.checkAlignment(false, true));
    }

    @Test
    void testWinMaxBehind() {
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 4));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(0, 5));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 3));
        assertTrue(board.checkWin(Mark.X, PawnColor.PINK, new Position(0, 3)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertTrue(bitboard.checkAlignment(true, true));
    }

    @Test
    void testNoWinGap() {
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 4));
        assertFalse(board.checkWin(Mark.X, PawnColor.PINK, new Position(0, 4)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertFalse(bitboard.checkAlignment(true, true));
    }

    @Test
    void testWinTotemInWay() {
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, 1));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 3));
        board.placeTotem(new Totem(Mark.X), new Position(0, 4));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 2));
        assertTrue(board.checkWin(Mark.X, PawnColor.PINK, new Position(0, 2)));

        //Test for bitboard
        Bitboard bitboard = new Bitboard(board);
        assertTrue(bitboard.checkAlignment(true, true));
    }

    @Test
    void testValidPawnPlacementsStart() {
        Position totemPos = new Position(2, 2);
        board.placeTotem(new Totem(Mark.X), totemPos);

        List<Position> expectedValidMoves = List.of(
                new Position(1, 2),
                new Position(2, 3),
                new Position(3, 2),
                new Position(2, 1)
        );

        List<Position> actualValidMoves = board.validPlacements(totemPos, false);
        assertTrue(expectedValidMoves.containsAll(actualValidMoves)
                && actualValidMoves.containsAll(expectedValidMoves));
    }

    @Test
    void testValidMovesStart() {
        Position totemPos = new Position(2, 2);
        board.placeTotem(new Totem(Mark.X), totemPos);

        List<Position> actualValidMoves = board.validPlacements(totemPos, true);

        assertTrue(actualValidMoves.contains(new Position(0, 2))); // Up
        assertTrue(actualValidMoves.contains(new Position(2, 5))); // Right
        assertTrue(actualValidMoves.contains(new Position(5, 2))); // Down
        assertTrue(actualValidMoves.contains(new Position(2, 0))); // Left

        assertEquals(10, actualValidMoves.size());
    }

    @Test
    void testValidMovesBlocked() {
        Position totemPos = new Position(2, 2);
        board.placeTotem(new Totem(Mark.X), totemPos);
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 2));

        List<Position> actualValidMoves = board.validPlacements(totemPos, true);

        assertFalse(actualValidMoves.contains(new Position(3, 2)));
        assertTrue(actualValidMoves.contains(new Position(0, 2)));
        assertTrue(actualValidMoves.contains(new Position(2, 5)));
        assertTrue(actualValidMoves.contains(new Position(2, 0)));

        assertEquals(7, actualValidMoves.size());
    }

    @Test
    void testValidMovesJumpFourMoves() {
        Position totemPos = new Position(2, 2);
        board.placeTotem(new Totem(Mark.X), totemPos);

        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(1, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(2, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(2, 1));

        List<Position> actualValidMoves = board.validPlacements(totemPos, true);

        assertTrue(actualValidMoves.contains(new Position(0, 2)));
        assertTrue(actualValidMoves.contains(new Position(2, 4)));
        assertTrue(actualValidMoves.contains(new Position(4, 2)));
        assertTrue(actualValidMoves.contains(new Position(2, 0)));

        assertEquals(4, actualValidMoves.size());
    }

    @Test
    void testMoveTotem() {
        Position startPos = new Position(2, 2);
        Position endPos = new Position(2, 4);
        Totem totem = new Totem(Mark.X);

        board.placeTotem(totem, startPos);
        board.moveTotem(totem, endPos);

        assertInstanceOf(Totem.class, board.getPiece(endPos));
        assertNull(board.getPiece(startPos));
    }

    @Test
    void testInvalidMoveTotem() {
        Position startPos = new Position(2, 2);
        Position endPos = new Position(5, 5);

        Totem totem = new Totem(Mark.X);

        board.placeTotem(totem, startPos);
        assertThrows(OxonoException.class, () -> board.moveTotem(totem, endPos));
    }

    @Test
    void testGenerateAllMovesSpecificPosition() {
        Totem totemO = new Totem(Mark.O);
        Totem totemX = new Totem(Mark.X);
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(0, 4));
        board.placeTotem(totemX, new Position(0, 5));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(1, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(1, 4));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(1, 5));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(2, 3));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(3, 4));
        board.placeTotem(totemO, new Position(3, 5));

        List<Move> actualMoves = board.generateAllMoves(new Player(PawnColor.BLACK, null));
        Move move = new Move(Mark.X, new Position(0, 5), new Position(0, 0), new Position(1, 0), PawnColor.BLACK);
        assertFalse(actualMoves.contains(move));
    }

}
