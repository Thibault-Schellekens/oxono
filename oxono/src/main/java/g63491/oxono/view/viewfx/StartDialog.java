package g63491.oxono.view.viewfx;

import g63491.oxono.model.model.GameSettings;
import g63491.oxono.model.model.PlayerStrategies;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class StartDialog extends Dialog<GameSettings> {
    private Spinner<Integer> sizeSpinner;
    private ChoiceBox<PlayerStrategies> playerStrategies;

    public StartDialog() {
        this.setTitle("Start Oxono");
        this.setHeaderText("Choose the game settings");

        createSizeSpinner();
        createStrategiesChoice();

        GridPane grid = createGrid();

        this.getDialogPane().setContent(grid);
        this.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        this.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return new GameSettings(
                        sizeSpinner.getValue(),
                        playerStrategies.getValue());
            }
            return null;
        });
    }

    private GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        grid.add(new Label("Board Size:"), 0, 0);
        grid.add(sizeSpinner, 1, 0);
        grid.add(new Label("Strategies:"), 0, 1);
        grid.add(playerStrategies, 1, 1);
        return grid;
    }

    private void createSizeSpinner() {
        sizeSpinner = new Spinner<>(6, 10, 6);
        sizeSpinner.setEditable(false);
    }

    private void createStrategiesChoice() {
        playerStrategies = new ChoiceBox<>();
        playerStrategies.setPrefWidth(200);
        playerStrategies.getItems().setAll(PlayerStrategies.values());
        playerStrategies.setValue(PlayerStrategies.HUMAN_VS_HUMAN);
    }
}
