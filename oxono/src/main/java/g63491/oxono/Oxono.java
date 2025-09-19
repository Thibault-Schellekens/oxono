package g63491.oxono;

import g63491.oxono.controller.OxonoController;
import g63491.oxono.model.model.Game;
import g63491.oxono.view.viewconsole.ConsoleView;


public class Oxono {

    public static void main(String[] args) {
        Game game = new Game();
        ConsoleView view = new ConsoleView();
        OxonoController controller = new OxonoController(game, view);
        controller.start();
    }

}
