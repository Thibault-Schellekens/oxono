package g63491.oxono;

import g63491.oxono.controller.OxonoFXController;
import g63491.oxono.model.model.Game;
import g63491.oxono.view.viewfx.MainView;
import javafx.application.Application;
import javafx.stage.Stage;

public class OxonoFXApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        Game game = new Game();
        MainView mainView = new MainView(primaryStage);
        OxonoFXController controller = new OxonoFXController(game, mainView);
    }

}
