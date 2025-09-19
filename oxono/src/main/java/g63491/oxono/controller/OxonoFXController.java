package g63491.oxono.controller;

import g63491.oxono.model.model.Game;
import g63491.oxono.model.model.Mark;
import g63491.oxono.model.model.Position;
import g63491.oxono.model.model.Totem;
import g63491.oxono.model.exception.OxonoException;
import g63491.oxono.model.observer.Observer;
import g63491.oxono.model.strategy.HumanStrategy;
import g63491.oxono.view.viewfx.MainView;
import g63491.oxono.view.viewfx.StartDialog;
import javafx.application.Platform;

public class OxonoFXController {
    private Game game;
    private MainView mainView;

    public OxonoFXController(Game game, MainView mainView) {
        this.game = game;
        this.mainView = mainView;

        this.game.registerObserver(mainView);
        mainView.setController(this);

        StartDialog dialog = new StartDialog();
        dialog.showAndWait().ifPresentOrElse(
                settings -> this.game.start(settings),
                Platform::exit
        );
    }

    public void addObserver(Observer o) {
        game.registerObserver(o);
    }

    public void handleSquareClick(Position pos) {
        try {
            if (!(game.getCurrentPlayerStrategy() instanceof HumanStrategy)) {
                mainView.setInformationFX("Invalid action!", "It's SmartPlayer's turn.");
                return;
            }
            if (game.getLastMovedMark() != null) {
                if (mainView.getBoard().isValidPlacementSelected(pos)) {
                    game.playPawn(pos);
                    mainView.getBoard().resetValidPlacements();
                }
            } else {
                if (game.getPiece(pos) instanceof Totem totem) {
                    Mark totemMark = totem.getMark();
                    mainView.getBoard().showValidMoves(game.getValidMoves(totemMark), totemMark);
                } else if (mainView.getBoard().isValidMoveSelected(pos)) {
                    Mark selectedTotemMark = mainView.getBoard().getSelectedTotemMark();
                    game.playTotem(selectedTotemMark, pos);
                    mainView.getBoard().showValidPlacements(game.getValidPiecePlacements(selectedTotemMark));
                }
            }
            updateUndoRedo();
        } catch (OxonoException e) {
            mainView.setInformationFX("Invalid action!", e.getMessage());
        }
    }

    public void undo() {
        game.undo();
        updateUndoRedo();
    }

    public void redo() {
        game.redo();
        updateUndoRedo();
    }

    public void giveUp() {
        game.giveUp();
    }

    public void nextMoveAI() {
        try {
            game.playSmartPlayerTurn();
            updateUndoRedo();
        } catch (OxonoException e) {
            mainView.setInformationFX("Invalid action from AI!", e.getMessage());
        }

    }

    private void updateUndoRedo() {
        mainView.getMenu().setUndoEnabled(game.canUndo());
        mainView.getMenu().setRedoEnabled(game.canRedo());
    }

}
