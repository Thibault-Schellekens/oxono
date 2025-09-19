package g63491.oxono.view.viewfx;

import g63491.oxono.controller.OxonoFXController;
import g63491.oxono.model.model.Game;
import g63491.oxono.model.observer.GameEvent;
import g63491.oxono.model.observer.Observer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class SmartPlayerButtons extends VBox implements Observer {
    private OxonoFXController controller;
    private Button nextMove = new Button("Next Move");

    public SmartPlayerButtons() {
        this.getChildren().add(nextMove);
        this.setAlignment(Pos.CENTER);
        nextMove.setOnAction(e -> nextMoveAI());
    }

    public void setController(OxonoFXController controller) {
        this.controller = controller;
    }

    private void nextMoveAI() {
        controller.nextMoveAI();
    }

    @Override
    public void update(Game game, GameEvent event) {
        switch (event.getEvent()) {
            case WIN, DRAW, GIVE_UP -> nextMove.setDisable(true);
        }
    }
}
