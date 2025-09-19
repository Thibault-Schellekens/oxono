package g63491.oxono.view.viewfx;

import g63491.oxono.controller.OxonoFXController;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCombination;

public class MenuFX extends MenuBar {
    private MenuItem undo = new MenuItem("Undo");
    private MenuItem redo = new MenuItem("Redo");
    private MenuItem quit = new MenuItem("Quit");
    private MenuItem give_up = new MenuItem("Give Up");

    private OxonoFXController controller;

    public MenuFX() {
        Menu menuEdit = new Menu("Action");

        undo.setAccelerator(KeyCombination.keyCombination("Ctrl+Z"));
        redo.setAccelerator(KeyCombination.keyCombination("Ctrl+Y"));

        undo.setOnAction(e -> undoCommand());
        redo.setOnAction(e -> redoCommand());
        give_up.setOnAction(e -> giveUpCommand());
        quit.setOnAction(e -> System.exit(0));

        menuEdit.getItems().addAll(undo, redo, give_up);

        Menu menuFile = new Menu("File");
        menuFile.getItems().add(quit);

        getMenus().addAll(menuFile, menuEdit);

        undo.setDisable(true);
        redo.setDisable(true);
    }

    public void setController(OxonoFXController controller) {
        this.controller = controller;
    }

    private void undoCommand() {
        controller.undo();
    }

    private void redoCommand() {
        controller.redo();
    }

    private void giveUpCommand() {
        controller.giveUp();
        give_up.setDisable(true);
    }

    public void setUndoEnabled(boolean enabled) {
        undo.setDisable(!enabled);
    }

    public void setRedoEnabled(boolean enabled) {
        redo.setDisable(!enabled);
    }
}
