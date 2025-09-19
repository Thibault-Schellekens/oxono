package g63491.oxono.view.viewfx;

import g63491.oxono.model.model.PawnColor;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class InformationFX extends HBox {
    private Label titleLabel = new Label();
    private Label messageLabel = new Label();

    public InformationFX() {
        super(10);
        setAlignment(Pos.CENTER);
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        messageLabel.setStyle("-fx-font-size: 16px;");
        this.getChildren().addAll(titleLabel, messageLabel);
    }

    public void setInfo(String info) {
        this.titleLabel.setText(info);
    }

    public void setText(String text) {
        this.messageLabel.setText(text);
    }

    public void showWinAlert(PawnColor currentPlayerColor) {
        titleLabel.setText("Game Over: Victory!");
        messageLabel.setText("Player: " + currentPlayerColor.name() + " has won!");
        String color = currentPlayerColor == PawnColor.PINK ? "red" : "black";
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        messageLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: " + color + ";");
    }

    public void showDrawAlert() {
        titleLabel.setText("Game Over: It's a Draw");
        messageLabel.setText("The game ended in a draw.");
    }
}
