package g63491.oxono.view.viewfx;

import g63491.oxono.controller.OxonoFXController;
import g63491.oxono.model.model.*;
import g63491.oxono.model.observer.GameEvent;
import g63491.oxono.model.observer.Observer;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class BoardFX extends GridPane implements Observer {

    private SquareFX[][] squares;
    private Mark selectedTotemMark;
    private OxonoFXController controller;

    private final List<SquareFX> validPlacementSquares;
    private final List<SquareFX> validMoveSquares;

    public BoardFX() {
        this.setAlignment(Pos.CENTER);
        this.validPlacementSquares = new ArrayList<>();
        this.validMoveSquares = new ArrayList<>();
    }

    public void setController(OxonoFXController controller) {
        this.controller = controller;
    }

    private void initializeBoardFX(int size) {
        squares = new SquareFX[size][size];
        this.setMaxSize(size*SquareFX.SIZE + 40, size*SquareFX.SIZE + 40);
        this.setMinSize(size*SquareFX.SIZE + 30, size*SquareFX.SIZE + 30);
        this.setBorder(new Border(new BorderStroke(Color.DARKBLUE, BorderStrokeStyle.SOLID, null, new BorderWidths(8))));
        this.setBackground(new Background(new BackgroundFill(Color.MEDIUMPURPLE, null, null)));
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Position pos = new Position(row, col);
                SquareFX square = new SquareFX();

                this.add(square, col, row);

                square.setOnMouseClicked(e -> onSquareClicked(pos));
                square.setOnMouseEntered(e -> square.setHoverEffect(true));
                square.setOnMouseExited(e -> square.setHoverEffect(false));

                squares[row][col] = square;
            }
        }
    }

    private void onSquareClicked(Position pos) {
        controller.handleSquareClick(pos);
    }

    public void showValidMoves(List<Position> validMoves, Mark totemMark) {
        resetValidMoves();
        this.selectedTotemMark = totemMark;
        for (Position pos : validMoves) {
            squares[pos.row()][pos.col()].setValidMove(true);
            validMoveSquares.add(squares[pos.row()][pos.col()]);
        }
    }

    public void showValidPlacements(List<Position> validPlacements) {
        resetValidPlacements();
        for (Position pos : validPlacements) {
            squares[pos.row()][pos.col()].setValidPlacement(true);
            validPlacementSquares.add(squares[pos.row()][pos.col()]);
        }
    }

    public boolean isValidMoveSelected(Position pos) {
        return squares[pos.row()][pos.col()].isValidMove();
    }

    public boolean isValidPlacementSelected(Position pos) {
        return squares[pos.row()][pos.col()].isValidPlacement();
    }

    public Mark getSelectedTotemMark() {
        return selectedTotemMark;
    }

    public void resetValidPlacements() {
        for (SquareFX square : validPlacementSquares) {
            square.setValidPlacement(false);
        }
        validPlacementSquares.clear();
    }

    public void resetValidMoves() {
        for (SquareFX square : validMoveSquares) {
            square.setValidMove(false);
        }
        validMoveSquares.clear();
    }

    @Override
    public void update(Game game, GameEvent event) {
        switch (event.getEvent()) {
            case GAME_START -> {
                Position totemXPosition = event.getValue("totemXPosition", Position.class);
                Position totemOPosition = event.getValue("totemOPosition", Position.class);
                Totem totemX = event.getValue("totemX", Totem.class);
                Totem totemO = event.getValue("totemO", Totem.class);

                initializeBoardFX(game.size());
                updateBoardStart(totemXPosition, totemOPosition, totemX, totemO);
            }
            case MOVE_TOTEM -> {
                Position fromPos = event.getValue("fromPosition", Position.class);
                Position toPos = event.getValue("toPosition", Position.class);
                Totem totem = event.getValue("totem", Totem.class);

                resetValidMoves();
                resetValidPlacements();
                updateMoveTotem(fromPos, toPos, totem);
            }
            case PLACE_PAWN -> {
                handlePlacePawn(event);
                resetValidPlacements();
            }
            case UNDO_PAWN -> {
                Totem totem = event.getValue("totem", Totem.class);
                Position pawnPosition = event.getValue("pawnPosition", Position.class);

                updatePlacePawn(pawnPosition, null);
                resetValidMoves();
                showValidPlacements(game.getValidPiecePlacements(totem.getMark()));
            }
            case UNDO_TOTEM -> {
                Position oldPos = event.getValue("oldPosition", Position.class);
                Position toPos = event.getValue("toPosition", Position.class);
                Totem totem = event.getValue("totem", Totem.class);

                updateMoveTotem(toPos, oldPos, totem);
                resetValidPlacements();
            }
            case REDO_TOTEM -> {
                Position oldPos = event.getValue("oldPosition", Position.class);
                Position toPos = event.getValue("toPosition", Position.class);
                Totem totem = event.getValue("totem", Totem.class);

                updateMoveTotem(oldPos, toPos, totem);
                resetValidMoves();
                showValidPlacements(game.getValidPiecePlacements(totem.getMark()));
            }
            case REDO_PAWN -> {
                Position pawnPos = event.getValue("pawnPosition", Position.class);
                Pawn pawn = event.getValue("pawn", Pawn.class);

                updatePlacePawn(pawnPos, pawn);
                resetValidPlacements();
            }
            case WIN -> {
                handlePlacePawn(event);
                disableAndResetBoard(game);
            }
            case DRAW -> {
                Position pawnPos = event.getValue("pawnPosition", Position.class);
                Pawn pawn = event.getValue("pawn", Pawn.class);
                updatePlacePawn(pawnPos, pawn);
                disableAndResetBoard(game);
            }
            case GIVE_UP -> {
                disableAndResetBoard(game);
            }
        }
    }

    private void disableAndResetBoard(Game game) {
        disableBoard(game.size());
        resetValidMoves();
        resetValidPlacements();
    }

    private void handlePlacePawn(GameEvent event) {
        Position pawnPos = event.getValue("pawnPosition", Position.class);
        Pawn pawn = event.getValue("pawn", Pawn.class);
        updatePlacePawn(pawnPos, pawn);
    }

    private void updatePlacePawn(Position pawnPos, Pawn pawn) {
        squares[pawnPos.row()][pawnPos.col()].updateSquareFX(pawn);
    }

    private void updateMoveTotem(Position fromPos, Position toPos, Totem totem) {

        SquareFX sourceSquare = squares[fromPos.row()][fromPos.col()];
        SquareFX targetSquare = squares[toPos.row()][toPos.col()];


        double startX = fromPos.col() * SquareFX.SIZE;
        double startY = fromPos.row() * SquareFX.SIZE;
        double endX = toPos.col() * SquareFX.SIZE;
        double endY = toPos.row() * SquareFX.SIZE;

        PieceFX movingPiece = sourceSquare.getPieceFX();
        sourceSquare.updateSquareFX(null);

        getChildren().add(movingPiece);
        movingPiece.setTranslateX(startX);
        movingPiece.setTranslateY(startY);

        TranslateTransition transition = new TranslateTransition(Duration.millis(300), movingPiece);
        transition.setFromX(startX);
        transition.setFromY(startY);
        transition.setToX(endX);
        transition.setToY(endY);

        transition.setOnFinished(e -> {
            getChildren().remove(movingPiece);
            targetSquare.updateSquareFX(totem);
        });

        transition.play();
    }

    private void updateBoardStart(Position totemXPosition, Position totemOPosition, Totem totemX, Totem totemO) {
        squares[totemXPosition.row()][totemXPosition.col()].updateSquareFX(totemX);
        squares[totemOPosition.row()][totemOPosition.col()].updateSquareFX(totemO);
    }

    private void disableBoard(int size) {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                squares[row][col].setDisable(true);
            }
        }
    }

}
