package g63491.oxono.view.viewfx;

import g63491.oxono.controller.OxonoFXController;
import g63491.oxono.model.model.Game;
import g63491.oxono.model.model.PawnColor;
import g63491.oxono.model.observer.GameEvent;
import g63491.oxono.model.observer.Observer;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class MainView extends BorderPane implements Observer {
    private BoardFX board;
    private MenuFX menu;
    private PawnStack pawnStackPink;
    private PawnStack pawnStackBlack;
    private SmartPlayerButtons smartPlayerButtons;
    private InformationFX informationFX;
    private Scene scene;
    private VBox center;
    private HBox container;

    public MainView(Stage primaryStage) {
        this.menu = new MenuFX();
        this.board = new BoardFX();
        this.pawnStackPink = new PawnStack(PawnColor.PINK);
        this.pawnStackBlack = new PawnStack(PawnColor.BLACK);
        this.smartPlayerButtons = new SmartPlayerButtons();
        this.informationFX = new InformationFX();
        ImageView oxonoImage = new ImageView(new Image("/images/oxono.png"));
        center = new VBox(10, oxonoImage);
        center.setAlignment(Pos.CENTER);
        container = new HBox(75, center);
        this.setCenter(container);
        container.setAlignment(Pos.CENTER);
        setBackgroundImage();
        scene = new Scene(this, Screen.getPrimary().getBounds().getWidth(), Screen.getPrimary().getBounds().getHeight());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Oxono Game");
        primaryStage.show();
    }

    private void initializeView() {
        this.setTop(menu);

        center.getChildren().addAll(board, smartPlayerButtons, informationFX);
        container.getChildren().addFirst(pawnStackPink);
        container.getChildren().add(pawnStackBlack);
    }

    public void setBackgroundImage() {
        BackgroundImage myBI = new BackgroundImage(new Image("/images/background.png", Screen.getPrimary().getBounds().getWidth(), Screen.getPrimary().getBounds().getHeight(), true, true)
                , BackgroundRepeat.REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
        this.setBackground(new Background(myBI));
    }

    public BoardFX getBoard() {
        return board;
    }

    public MenuFX getMenu() {
        return menu;
    }

    public void setController(OxonoFXController controller) {
        this.board.setController(controller);
        this.menu.setController(controller);
        this.smartPlayerButtons.setController(controller);

        controller.addObserver(board);
        controller.addObserver(pawnStackPink);
        controller.addObserver(pawnStackBlack);
        controller.addObserver(smartPlayerButtons);
    }

    public void setInformationFX(String info, String text) {
        informationFX.setInfo(info);
        informationFX.setText(text);
    }

    private void resetInformation() {
        setInformationFX("", "");
    }

    @Override
    public void update(Game game, GameEvent event) {
        switch (event.getEvent()) {
            case GAME_START -> initializeView();
            case MOVE_TOTEM, PLACE_PAWN, UNDO_PAWN, UNDO_TOTEM, REDO_PAWN, REDO_TOTEM -> {
                resetInformation();
                blockForDuration(scene, 300);
            }
            case WIN, GIVE_UP -> {
                PawnColor currentPlayerColor = event.getValue("currentPlayerColor", PawnColor.class);
                informationFX.showWinAlert(currentPlayerColor);
            }
            case DRAW -> {
                informationFX.showDrawAlert();
            }
        }
    }

    private void blockForDuration(Scene scene, double millis) {
        Stage modal = new Stage(StageStyle.TRANSPARENT);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(scene.getWindow());


        modal.setScene(new Scene(new StackPane(), 1, 1));
        modal.getScene().setFill(null);

        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(e -> modal.close());

        modal.show();
        pause.play();
    }
}
