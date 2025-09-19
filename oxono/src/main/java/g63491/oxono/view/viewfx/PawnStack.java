package g63491.oxono.view.viewfx;

import g63491.oxono.model.model.*;
import g63491.oxono.model.observer.GameEvent;
import g63491.oxono.model.observer.Observer;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class PawnStack extends VBox implements Observer {
    private PawnColor color;
    private Label currentPlayerLbl;

    public PawnStack(PawnColor color) {
        super(75);
        this.setAlignment(Pos.CENTER);
        this.color = color;
        HBox stackBox = new HBox(40);
        stackBox.setAlignment(Pos.CENTER);
        for (Mark mark : Mark.values()) {
            createPawnStack(stackBox, mark);
        }
        currentPlayerLbl = new Label(color.name());
        currentPlayerLbl.setFont(new Font(30));
        currentPlayerLbl.setTextFill(Color.GRAY);
        this.getChildren().addAll(stackBox, currentPlayerLbl);
    }

    private void createPawnStack(HBox stackBox, Mark mark) {
        VBox vbox = new VBox(-75);
        for (int i = 0; i < 8; i++) {
            PawnFX pawn = new PawnFX(color);
            pawn.setMark(mark);
            vbox.getChildren().add(pawn);
        }
        stackBox.getChildren().add(vbox);
    }


    private void removePawn(Pawn pawn) {
        if (this.color != pawn.getColor()) return;
        HBox stackBox = (HBox) this.getChildren().getFirst();
        VBox v = (VBox) stackBox.getChildren().get(pawn.getMark().ordinal());
        Node token = v.getChildren().getLast();
        TranslateTransition transition = new TranslateTransition(Duration.millis(300), token);
        transition.setByY(-50);
        transition.setOnFinished(event -> v.getChildren().remove(token));
        transition.play();
    }

    private void addPawn(PawnColor color, Mark mark) {
        if (this.color != color) return;
        HBox stackBox = (HBox) this.getChildren().getFirst();
        VBox v = (VBox) stackBox.getChildren().get(mark.ordinal());
        PawnFX pawn = new PawnFX(color);
        pawn.setMark(mark);
        v.getChildren().add(pawn);
    }

    private void updateColor(PawnColor currentPlayerColor) {
        Color color;
        if (currentPlayerColor != this.color) {
            color = Color.GRAY;
        } else {
            color = (currentPlayerColor == PawnColor.PINK) ? Color.DEEPPINK : Color.rgb(40, 40, 40);
        }
        currentPlayerLbl.setTextFill(color);
    }

    @Override
    public void update(Game game, GameEvent event) {
        switch (event.getEvent()) {
            case GAME_START -> {
                PawnColor currentPlayerColor = event.getValue("currentPlayerColor", PawnColor.class);
                updateColor(currentPlayerColor);
            }
            case PLACE_PAWN, REDO_PAWN -> {
                PawnColor currentPlayerColor = event.getValue("currentPlayerColor", PawnColor.class);
                Pawn pawn = event.getValue("pawn", Pawn.class);
                removePawn(pawn);
                updateColor(currentPlayerColor);
            }
            case WIN, DRAW -> {
                Pawn pawn = event.getValue("pawn", Pawn.class);
                removePawn(pawn);
            }
            case UNDO_PAWN -> {
                PawnColor currentPlayerColor = event.getValue("currentPlayerColor", PawnColor.class);
                Mark lastMovedMark = event.getValue("lastMovedMark", Mark.class);
                addPawn(currentPlayerColor, lastMovedMark);
                updateColor(currentPlayerColor);
            }
        }
    }
}
