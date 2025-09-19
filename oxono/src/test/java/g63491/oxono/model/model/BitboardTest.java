package g63491.oxono.model.model;

import g63491.oxono.model.strategy.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BitboardTest {

    private Bitboard b;

    @BeforeEach
    void setUp() {
        b = new Bitboard();
    }

    @Test
    void testGetPiece_pinkX_position0_0() {
        b.placePawn(true, true, 0, 0);

        assertInstanceOf(Pawn.class, b.getPiece(new Position(0, 0)));
        Pawn pawn = (Pawn) b.getPiece(new Position(0, 0));
        assertSame(pawn.getColor(), PawnColor.PINK);
        assertSame(pawn.getMark(), Mark.X);
    }

    @Test
    void testGetPiece_pinkX_position1_4() {
        b.placePawn(false, false, 1, 4);

        assertInstanceOf(Pawn.class, b.getPiece(new Position(1, 4)));
        Pawn pawn = (Pawn) b.getPiece(new Position(1, 4));
        assertSame(pawn.getColor(), PawnColor.BLACK);
        assertSame(pawn.getMark(), Mark.O);
    }

    @Test
    void testGetPiece_blueX_position2_2() {
        b.placePawn(true, false, 2, 2);

        assertInstanceOf(Pawn.class, b.getPiece(new Position(2, 2)));
        Pawn pawn = (Pawn) b.getPiece(new Position(2, 2));
        assertSame(pawn.getColor(), PawnColor.PINK);
        assertSame(pawn.getMark(), Mark.O);
    }

    @Test
    void testGetPiece_blueO_position5_5() {
        b.placePawn(false, true, 5, 5);

        assertInstanceOf(Pawn.class, b.getPiece(new Position(5, 5)));
        Pawn pawn = (Pawn) b.getPiece(new Position(5, 5));
        assertSame(pawn.getColor(), PawnColor.BLACK);
        assertSame(pawn.getMark(), Mark.X);
    }

    @Test
    void testGetPiece_blueO_position4_3() {
        b.placeTotem(false, 4, 3);

        assertInstanceOf(Totem.class, b.getPiece(new Position(4, 3)));
        Totem totem = (Totem) b.getPiece(new Position(4, 3));
        assertSame(totem.getMark(), Mark.O);
    }

    @Test
    void testGetPiece_pinkTotem_position4_2() {
        b.placeTotem(true, 4, 2);

        assertInstanceOf(Totem.class, b.getPiece(new Position(4, 2)));
        Totem totem = (Totem) b.getPiece(new Position(4, 2));
        assertSame(totem.getMark(), Mark.X);
    }



    // O Tests with mixed placements,
    @Test
    void testAlignment_O_vertical() {
        b.placePawn(false, false, 0, 0);  // Blue O
        b.placePawn(true, false, 1, 0);   // Pink O
        b.placePawn(true, false, 2, 0);   // Pink O
        b.placePawn(true, false, 3, 0);   // Pink O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertTrue(b.checkAlignment(true, false));    // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertTrue(b.checkAlignment(false, false));  // Check Blue O
    }

    @Test
    void testAlignment_O_vertical_reverse() {
        b.placePawn(false, false, 3, 0);  // Blue O
        b.placePawn(true, false, 2, 0);   // Pink O
        b.placePawn(true, false, 1, 0);   // Pink O
        b.placePawn(true, false, 0, 0);   // Pink O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertTrue(b.checkAlignment(true, false));    // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertTrue(b.checkAlignment(false, false));  // Check Blue O
    }

    @Test
    void testAlignment_O_horizontal() {
        b.placePawn(true, false, 0, 0);   // Pink O
        b.placePawn(false, false, 0, 1);  // Blue O
        b.placePawn(false, false, 0, 2);  // Blue O
        b.placePawn(false, false, 0, 3);  // Blue O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertTrue(b.checkAlignment(true, false));   // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertTrue(b.checkAlignment(false, false));   // Check Blue O
    }

    // X Tests with mixed placements
    @Test
    void testAlignment_X_vertical() {
        b.placePawn(true, true, 0, 0);    // Pink X
        b.placePawn(false, true, 1, 0);   // Blue X
        b.placePawn(false, true, 2, 0);   // Blue X
        b.placePawn(false, true, 3, 0);   // Blue X
        assertTrue(b.checkAlignment(true, true));    // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertTrue(b.checkAlignment(false, true));    // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }

    @Test
    void testAlignment_X_horizontal() {
        b.placePawn(false, true, 0, 0);   // Blue X
        b.placePawn(true, true, 0, 1);    // Pink X
        b.placePawn(true, true, 0, 2);    // Pink X
        b.placePawn(true, true, 0, 3);    // Pink X
        assertTrue(b.checkAlignment(true, true));     // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertTrue(b.checkAlignment(false, true));   // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }

    // Mixed mark tests
    @Test
    void testAlignment_mixed_vertical() {
        b.placePawn(true, true, 0, 0);    // Pink X
        b.placePawn(false, false, 1, 0);  // Blue O
        b.placePawn(true, true, 2, 0);    // Pink X
        b.placePawn(false, false, 3, 0);  // Blue O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }

    @Test
    void testAlignment_mixed_horizontal() {
        b.placePawn(false, true, 0, 0);   // Blue X
        b.placePawn(true, false, 0, 1);   // Pink O
        b.placePawn(false, true, 0, 2);   // Blue X
        b.placePawn(true, false, 0, 3);   // Pink O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }

    // Near win scenarios with mixed placements
    @Test
    void testNearWin_mixed_horizontal() {
        b.placePawn(true, true, 0, 0);    // Pink X
        b.placePawn(false, true, 0, 1);   // Blue X
        b.placePawn(false, true, 0, 2);   // Blue X
        b.placePawn(true, false, 0, 3);   // Pink O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }

    @Test
    void testNearWin_mixed_vertical() {
        b.placePawn(false, false, 0, 0);  // Blue O
        b.placePawn(true, false, 1, 0);   // Pink O
        b.placePawn(true, true, 2, 0);    // Pink X
        b.placePawn(false, false, 3, 0);  // Blue O
        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }

    // Complex board scenarios
    @Test
    void testComplex_mixed_placements() {
        // Create multiple near-wins with mixed colors and marks
        b.placePawn(true, true, 0, 0);    // Pink X
        b.placePawn(false, false, 0, 1);  // Blue O
        b.placePawn(true, false, 0, 2);   // Pink O
        b.placePawn(false, true, 0, 3);   // Blue X

        b.placePawn(false, true, 1, 0);   // Blue X
        b.placePawn(true, false, 1, 1);   // Pink O
        b.placePawn(false, false, 1, 2);  // Blue O
        b.placePawn(true, true, 1, 3);    // Pink X

        assertFalse(b.checkAlignment(true, true));    // Check Pink X
        assertFalse(b.checkAlignment(true, false));   // Check Pink O
        assertFalse(b.checkAlignment(false, true));   // Check Blue X
        assertFalse(b.checkAlignment(false, false));  // Check Blue O
    }


    @Test
    void testGenerateMoves() {
        Board board = new Board(6);
        board.placeTotem(new Totem(Mark.X), new Position(2, 2));
        board.placeTotem(new Totem(Mark.O), new Position(3, 3));

        List<Move> expected = board.generateAllMoves(new Player(PawnColor.PINK, null));
        b.syncBitboardWithBoard(board);
        List<Move> actual = b.generateAllMoves(new Player(PawnColor.PINK, null));

        assertTrue(actual.containsAll(expected));
        assertTrue(expected.containsAll(actual));
    }

    @Test
    void testGenerateMove_specificPosition() {
        Board board = new Board(6);
        board.placeTotem(new Totem(Mark.X), new Position(3, 1));
        board.placeTotem(new Totem(Mark.O), new Position(2, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(2, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(3, 3));
        List<Move> expected = board.generateAllMoves(new Player(PawnColor.PINK, null));
        b.syncBitboardWithBoard(board);
        List<Move> actual = b.generateAllMoves(new Player(PawnColor.PINK, null));

        assertTrue(actual.containsAll(expected));
        assertTrue(expected.containsAll(actual));
    }

    @Test
    void isSurrounded_true() {
        b.placePawn(true, true, 1, 2);
        b.placePawn(true, true, 3, 2);
        b.placePawn(true, true, 2, 1);
        b.placePawn(true, true, 2, 3);
        b.placeTotem(true, 2, 2);
        int pos = 2 * 6 + 2;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_false() {
        b.placePawn(true, true, 1, 2);
        b.placePawn(true, true, 3, 2);
        b.placePawn(true, true, 2, 1);
        b.placeTotem(true, 2, 2);
        int pos = 2 * 6 + 2;
        assertFalse(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_edge_left() {
        b.placePawn(true, true, 1, 0);
        b.placePawn(true, true, 2, 1);
        b.placePawn(true, true, 3, 0);
        int row = 2;
        int col = 0;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_edge_right() {
        b.placePawn(true, true, 0, 5);
        b.placePawn(true, true, 1, 4);
        b.placePawn(true, true, 2, 5);
        int row = 1;
        int col = 5;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_edge_top() {
        b.placePawn(true, true, 0, 2);
        b.placePawn(true, true, 1, 3);
        b.placePawn(true, true, 0, 4);
        int row = 0;
        int col = 3;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_edge_bottom() {
        b.placePawn(true, true, 5, 2);
        b.placePawn(true, true, 4, 3);
        b.placePawn(true, true, 5, 4);
        int row = 5;
        int col = 3;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_corner_topLeft() {
        b.placePawn(true, true, 1, 0);
        b.placePawn(true, true, 0, 1);
        int row = 0;
        int col = 0;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_corner_topRight() {
        b.placePawn(true, true, 0, 4);
        b.placePawn(true, true, 1, 5);
        int row = 0;
        int col = 5;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_corner_bottomLeft() {
        b.placePawn(true, true, 4, 0);
        b.placePawn(true, true, 5, 1);
        int row = 5;
        int col = 0;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void isSurrounded_true_corner_bottomRight() {
        b.placePawn(true, true, 5, 4);
        b.placePawn(true, true, 4, 5);
        int row = 5;
        int col = 5;
        b.placeTotem(true, row, col);
        int pos = row * 6 + col;
        assertTrue(b.isSurrounded(pos));
    }

    @Test
    void testValidMovesJump_fourMoves() {
        Board board = new Board(6);
        Position totemPos = new Position(2, 2);
        board.placeTotem(new Totem(Mark.X), totemPos);
        board.placeTotem(new Totem(Mark.O), new Position(3, 3));

        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(1, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(2, 3));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(3, 2));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(2, 1));

        b.syncBitboardWithBoard(board);

        List<Move> actual = b.generateAllMoves(new Player(PawnColor.PINK, null));
        List<Move> expected = board.generateAllMoves(new Player(PawnColor.PINK, null));

        assertTrue(actual.containsAll(expected));
        assertTrue(expected.containsAll(actual));
    }

    @Test
    void testValidMovesJump_canGoEverywhere() {
        Board board = new Board(6);
        Position totemPos = new Position(0, 0);
        board.placeTotem(new Totem(Mark.X), totemPos);
        board.placeTotem(new Totem(Mark.O), new Position(3, 3));

        for (int i = 1; i < 6; i++) {
            board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, i));
            board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(i, 0));
        }
        b.syncBitboardWithBoard(board);

        List<Move> actual = b.generateAllMoves(new Player(PawnColor.PINK, null));
        List<Move> expected = board.generateAllMoves(new Player(PawnColor.PINK, null));

        assertTrue(actual.containsAll(expected));
        assertTrue(expected.containsAll(actual));
    }

    @Test
    void testValidMoves_specificBoardCrash() {
        Board board = new Board(6);
        board.placeTotem(new Totem(Mark.X), new Position(5, 1));
        board.placeTotem(new Totem(Mark.O), new Position(4, 1));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(2, 0));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.PINK), new Position(4, 0));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(3, 1));
        board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(4, 2));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.PINK), new Position(4, 3));
        board.placePawnTest(new Pawn(Mark.O, PawnColor.BLACK), new Position(5, 2));

        b.syncBitboardWithBoard(board);
        List<Move> actual = b.generateAllMoves(new Player(PawnColor.PINK, null));
        List<Move> expected = board.generateAllMoves(new Player(PawnColor.PINK, null));
        for (Move move : actual) {
            if (!expected.contains(move)) {
                System.out.println(move);
            }
        }

        assertTrue(actual.containsAll(expected));
        assertTrue(expected.containsAll(actual));
    }

    @Test
    void testMobilityTotem_Start() {
        b.placeTotem(true, 2, 2);
        b.placeTotem(false, 3, 3);
        int actual = b.countTotemPlacements(Mark.X);
        int expected = 10;
        assertEquals(expected, actual);
    }

    @Test
    void testMobilityTotem_canJump() {
        b.placeTotem(true, 2, 2);
        b.placeTotem(false, 3, 3);
        b.placePawn(true, true, 1, 2);
        b.placePawn(true, true, 3, 2);
        b.placePawn(true, true, 2, 1);
        b.placePawn(true, true, 2, 3);

        int actual = b.countTotemPlacements(Mark.X);
        int expected = 4;
        assertEquals(expected, actual);
    }

    @Test
    void testMobilityTotem_canGoEverywhere() {
        Board board = new Board(6);
        Position totemPos = new Position(0, 0);
        board.placeTotem(new Totem(Mark.X), totemPos);
        board.placeTotem(new Totem(Mark.O), new Position(3, 3));

        for (int i = 1; i < 6; i++) {
            board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(0, i));
            board.placePawnTest(new Pawn(Mark.X, PawnColor.BLACK), new Position(i, 0));
        }
        b.syncBitboardWithBoard(board);

        int actual = b.countTotemPlacements(Mark.X);
        int expected = 24;
        assertEquals(expected, actual);
    }

    @Test
    void checkWin_allPossibilities_vertical() {
        for (Mark mark : Mark.values()) {
            boolean isX = mark == Mark.X;
            for (PawnColor color : PawnColor.values()) {
                boolean isPink = color == PawnColor.PINK;
                for (int col = 0; col < 6; col++) {
                    for (int row = 0; row < 3; row++) {
                        for (int i = row; i < 4 + row; i++) {
                            b.placePawn(isPink, isX, i, col);
                        }
                        b.printBitboard();
                        assertTrue(b.checkAlignment(isPink, isX));
                        for (int i = row; i < 4 + row; i++) {
                            b.remove(i, col);
                        }
                    }
                }
            }
        }
    }

    @Test
    void checkWin_allPossibilities_horizontal() {
        for (Mark mark : Mark.values()) {
            boolean isX = mark == Mark.X;
            for (PawnColor color : PawnColor.values()) {
                boolean isPink = color == PawnColor.PINK;
                for (int row = 0; row < 6; row++) {
                    for (int col = 0; col < 3; col++) {
                        for (int i = col; i < 4 + col; i++) {
                            b.placePawn(isPink, isX, row, i);
                        }
                        b.printBitboard();
                        assertTrue(b.checkAlignment(isPink, isX));
                        for (int i = col; i < 4 + col; i++) {
                            b.remove(row, i);
                        }
                    }
                }
            }
        }
    }

    @Test
    void generateAllMoves_specificPosition() {
        b.placePawn(true, true, 0, 1);
        b.placePawn(true, true, 1, 0);
        b.placePawn(true, true, 2, 0);
        b.placePawn(true, true, 3, 1);

        b.placePawn(true, false, 1, 1);
        b.placePawn(true, false, 2, 4);

        b.placePawn(false, true, 0, 3);
        b.placePawn(false, true, 2, 2);
        b.placePawn(false, true, 3, 2);

        b.placePawn(false, false, 1, 2);
        b.placePawn(false, false, 1, 5);
        b.placePawn(false, false, 2, 3);

        b.placeTotem(true, 0, 2);
        b.placeTotem(false, 2, 5);
        b.printBitboard();

        List<Move> moves = b.generateAllMoves(new Player(PawnColor.PINK, null));
        for (Move move : moves) {
            System.out.println(move);
        }
        Move expected = new Move(Mark.X, new Position(0, 2), new Position(0, 0), new Position(2, 1), PawnColor.PINK);
        assertTrue(moves.contains(expected));
    }

    @Test
    void testCheckAlignment_specificPosition_1() {
        b.placePawn(true, true, 1, 5);
        b.placePawn(true, true, 2, 0);
        b.placePawn(false, true, 2, 1);
        b.placePawn(false, true, 2, 2);
        b.placePawn(true, false, 3, 3);
        b.placeTotem(true, 1, 4);
        b.placeTotem(false, 4, 3);
        b.printBitboard();

        assertFalse(b.checkAlignment(true, true));
        assertFalse(b.checkAlignment(true, false));
        assertFalse(b.checkAlignment(false, true));
        assertFalse(b.checkAlignment(false, false));
    }

    @Test
    void testCheckAlignment_specificPosition_2() {
        b.placePawn(true, true, 2, 1);
        b.placePawn(true, false, 1, 3);
        b.placePawn(true, false, 2, 3);
        b.placePawn(true, false, 3, 1);
        b.placePawn(false, true, 2, 2);
        b.placePawn(false, false, 2, 4);
        b.placePawn(false, false, 2, 5);
        b.placePawn(false, false, 3, 0);
        b.placeTotem(true, 1, 1);
        b.placeTotem(false, 2, 0);

        b.printBitboard();
        assertFalse(b.checkAlignment(true, true));
        assertFalse(b.checkAlignment(true, false));
        assertFalse(b.checkAlignment(false, true));
        assertFalse(b.checkAlignment(false, false));
    }

}