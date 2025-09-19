package g63491.oxono.model.model;

import g63491.oxono.model.exception.OxonoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game();
        game.start(new GameSettings());
    }

    @Test
    void testInitialTotemsPlacement() {
        Piece totemX = game.getPiece(new Position(2, 2));
        Piece totemO = game.getPiece(new Position(3, 3));
        assertInstanceOf(Totem.class, totemX);
        assertInstanceOf(Totem.class, totemO);
        assertEquals(Mark.X, totemX.getMark());
        assertEquals(Mark.O, totemO.getMark());
    }

    @Test
    void testValidTotemMove() {
        game.playTotem(Mark.X, new Position(2, 3));

        Piece newPiece = game.getPiece(new Position(2, 3));
        Piece oldPiece = game.getPiece(new Position(2, 2));

        assertInstanceOf(Totem.class, newPiece);
        assertEquals(Mark.X, newPiece.getMark());
        assertNull(oldPiece);
    }

    @Test
    void testInvalidTotemMove() {
        game.playTotem(Mark.X, new Position(2, 3));
        assertThrows(OxonoException.class, () -> game.playTotem(Mark.X, new Position(5, 5)));
    }

    @Test
    void testInvalidPawnMove() {
        assertThrows(OxonoException.class, () -> game.playPawn(new Position(2, 1)));
    }

    @Test
    void testValidPawnMove() {
        game.playTotem(Mark.X, new Position(2, 3));
        game.playPawn(new Position(2, 2));

        Piece pawnPiece = game.getPiece(new Position(2, 2));
        assertInstanceOf(Piece.class, pawnPiece);
        assertEquals(Mark.X, pawnPiece.getMark());
    }

    @Test
    void testInvalidPawnMoveNoMarkLeft() {
        game.playTotem(Mark.X, new Position(2, 3));
        game.playPawn(new Position (2, 2));
        game.playTotem(Mark.X, new Position(0, 3));
        game.playPawn(new Position(0, 4));
        game.playTotem(Mark.X, new Position(1, 3));
        game.playPawn(new Position(0, 3));
        game.playTotem(Mark.X, new Position(1, 0));
        game.playPawn(new Position(0, 0));
        game.playTotem(Mark.X, new Position(5, 0));
        game.playPawn(new Position(4, 0));
        game.playTotem(Mark.X, new Position(5, 2));
        game.playPawn(new Position(4, 2));
        game.playTotem(Mark.X, new Position(5, 3));
        game.playPawn(new Position(5, 4));
        game.playTotem(Mark.X, new Position(4, 3));
        game.playPawn(new Position(5, 3));
        game.playTotem(Mark.X, new Position(4, 4));
        game.playPawn(new Position(4, 3));
        game.playTotem(Mark.O, new Position(3, 5));
        game.playPawn(new Position(4, 5));
        game.playTotem(Mark.X, new Position(1, 4));
        game.playPawn(new Position(1, 5));
        game.playTotem(Mark.O, new Position(2, 5));
        game.playPawn(new Position(3, 5));
        game.playTotem(Mark.X, new Position(1, 0));
        game.playPawn(new Position(2, 0));
        game.playTotem(Mark.O, new Position(2, 3));
        game.playPawn(new Position(2, 4));
        game.playTotem(Mark.X, new Position(1, 1));
        game.playPawn(new Position(0, 1));
        game.playTotem(Mark.O, new Position(3, 3));
        game.playPawn(new Position(3, 2));

        assertThrows(OxonoException.class, () -> game.playTotem(Mark.O, new Position(1, 2)));
    }

    @Test
    void testPlayerSwitch() {
        game.playTotem(Mark.X, new Position(2, 3));
        game.playPawn(new Position(2, 2));

        Pawn pawnRed = (Pawn) game.getPiece(new Position(2, 2));
        assertInstanceOf(Pawn.class, pawnRed);
        assertEquals(PawnColor.PINK, pawnRed.getColor());

        game.playTotem(Mark.O, new Position(3, 5));
        game.playPawn(new Position(4, 5));

        Pawn pawnBlue = (Pawn) game.getPiece(new Position(4, 5));
        assertInstanceOf(Pawn.class, pawnBlue);
        assertEquals(PawnColor.BLACK, pawnBlue.getColor());
    }

    @Test
    void testGameWon() {
        game.playTotem(Mark.X, new Position(5, 2));
        game.playPawn(new Position(4, 2));
        assertFalse(game.isWon());

        game.playTotem(Mark.X, new Position(5, 3));
        game.playPawn(new Position(4, 3));
        assertFalse(game.isWon());

        game.playTotem(Mark.X, new Position(5, 4));
        game.playPawn(new Position(4, 4));
        assertFalse(game.isWon());

        game.playTotem(Mark.X, new Position(5, 5));
        game.playPawn(new Position(4, 5));
        assertTrue(game.isWon());
    }

    @Test
    void testUndoRedoTotemMove() {
        // Initial state - RED player's turn
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        // Move totem X
        game.playTotem(Mark.X, new Position(3, 2));
        assertEquals(Mark.X, game.getLastMovedMark());
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        // Undo totem move
        game.undo();
        assertNull(game.getLastMovedMark());
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        // Redo totem move
        game.redo();
        assertEquals(Mark.X, game.getLastMovedMark());
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());
    }

    @Test
    void testUndoRedoPawnPlacement() {
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        game.playTotem(Mark.X, new Position(3, 2));
        game.playPawn(new Position(4, 2));

        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());
        assertNull(game.getLastMovedMark());

        game.undo();
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());
        assertEquals(Mark.X, game.getLastMovedMark());

        game.redo();
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());
        assertNull(game.getLastMovedMark());
    }

    @Test
    void testCompleteSequence() {
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        game.playTotem(Mark.X, new Position(3, 2));
        assertEquals(Mark.X, game.getLastMovedMark());
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        game.playPawn(new Position(4, 2));
        assertNull(game.getLastMovedMark());
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());

        game.playTotem(Mark.O, new Position(3, 5));
        assertEquals(Mark.O, game.getLastMovedMark());
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());

        game.undo();
        assertNull(game.getLastMovedMark());
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());
        assertNull(game.getPiece(new Position(3, 5)));
        assertInstanceOf(Totem.class, game.getPiece(new Position(3, 3)));

        game.redo();
        assertEquals(Mark.O, game.getLastMovedMark());
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());

        game.playPawn(new Position(3, 4));
        assertNull(game.getLastMovedMark());
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());

        game.undo();
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());
        assertEquals(Mark.O, game.getLastMovedMark());

        game.undo();
        assertEquals(PawnColor.BLACK, game.getCurrentPlayerColor());
        assertNull(game.getLastMovedMark());

        game.undo();
        assertEquals(PawnColor.PINK, game.getCurrentPlayerColor());
        assertEquals(Mark.X, game.getLastMovedMark());
    }

    @Test
    void testUndoRedoJump() {
        game.playTotem(Mark.X, new Position(5, 2));
        game.playPawn(new Position(5, 3));
        game.playTotem(Mark.X, new Position(5, 0));
        game.playPawn(new Position(5, 1));
        game.playTotem(Mark.X, new Position(4, 0));
        game.playPawn(new Position(3, 0));
        game.playTotem(Mark.X, new Position(5, 0));
        game.playPawn(new Position(4, 0));
        List<Position> moves = game.getValidMoves(Mark.X);
        game.playTotem(Mark.X, new Position(2, 0));
        game.undo();
        assertInstanceOf(Totem.class, game.getPiece(new Position(5, 0)));
        assertNull(game.getPiece(new Position(2, 0)));
        assertTrue(moves.containsAll(game.getValidMoves(Mark.X)) && game.getValidMoves(Mark.X).containsAll(moves));

        game.redo();
        assertInstanceOf(Totem.class, game.getPiece(new Position(2, 0)));
        assertNull(game.getPiece(new Position(5, 0)));
    }

}