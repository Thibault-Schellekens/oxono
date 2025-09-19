package g63491.oxono.view.viewfx;

import g63491.oxono.model.model.Pawn;
import g63491.oxono.model.model.Piece;
import g63491.oxono.model.model.Totem;
import javafx.animation.TranslateTransition;
import javafx.scene.Cursor;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class SquareFX extends StackPane {

    private boolean validMove;
    private boolean validPlacement;
    protected static final int SIZE = 75;
    private PieceFX pieceFX;
    private static final Color BASE_COLOR = Color.MEDIUMPURPLE;

    public SquareFX() {
        this.validMove = false;
        this.validPlacement = false;
        setupSquare();
    }

    private void setupSquare() {
        this.setMinSize(SIZE, SIZE);
        this.setBorder(new Border(new BorderStroke(Color.BLUEVIOLET,
                BorderStrokeStyle.SOLID, new CornerRadii(10), new BorderWidths(2))));
        this.setBackground(new Background(new BackgroundFill(BASE_COLOR, null, null)));
    }

    public void setHoverEffect(boolean hover) {
        String style;
        if (validMove) {
            style = "-fx-background-color: rgba(255, 255, 0, 0.6); -fx-background-radius: 10;";
            this.setCursor(Cursor.HAND);
        } else if (validPlacement) {
            style = "-fx-background-color: rgba(0, 255, 0, 0.2); -fx-background-radius: 10;";
            this.setCursor(Cursor.HAND);
        } else {
            style = "-fx-background-color: purple; -fx-background-radius: 10;";
            this.setCursor(Cursor.DEFAULT);
        }
        setStyle(hover ? style : "");
    }

    public void setValidMove(boolean isValid) {
        this.setBackground(new Background(new BackgroundFill(
                isValid ? Color.BEIGE : BASE_COLOR, new CornerRadii(10), null)));
        this.validMove = isValid;
    }

    public boolean isValidMove() {
        return validMove;
    }

    public void setValidPlacement(boolean isValid) {
        this.setBackground(new Background(new BackgroundFill(
                isValid ? Color.LIGHTGREEN : BASE_COLOR, new CornerRadii(10), null)));
        this.validPlacement = isValid;
    }

    public boolean isValidPlacement() {
        return validPlacement;
    }

    public void updateSquareFX(Piece piece) {
        if (piece == null) {
            if (!validMove && !validPlacement) {
                this.setBackground(new Background(new BackgroundFill(BASE_COLOR, null, null)));            }
            this.getChildren().clear();
            return;
        }

        if (piece instanceof Pawn pawn) {
            pieceFX = new PawnFX(pawn.getColor());
            TranslateTransition dropAnimation = new TranslateTransition(Duration.millis(600), pieceFX);
            pieceFX.setTranslateY(-SIZE);
            pieceFX.setVisible(true);
            
            dropAnimation.setFromY(-SIZE);
            dropAnimation.setToY(0);


            dropAnimation.play();
        } else if (piece instanceof Totem) {
            pieceFX = new TotemFX();
        }

        pieceFX.setMark(piece.getMark());

        this.getChildren().add(pieceFX);
    }

    public PieceFX getPieceFX() {
        return pieceFX;
    }
}

