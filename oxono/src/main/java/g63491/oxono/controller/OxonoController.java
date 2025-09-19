package g63491.oxono.controller;

import g63491.oxono.model.model.*;
import g63491.oxono.model.exception.OxonoException;
import g63491.oxono.model.strategy.HumanStrategy;
import g63491.oxono.view.viewconsole.ConsoleView;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OxonoController {

    private Game game;
    private ConsoleView view;

    public OxonoController(Game game, ConsoleView view) {
        this.game = game;
        this.view = view;
        game.registerObserver(view);
    }

    public void start() {
        int size = Integer.parseInt(view.input("Enter board size: "));
        PlayerStrategies playerStrategies = choosePlayerStrategy();
        GameSettings settings = new GameSettings(size, playerStrategies);
        game.start(settings);

        while (!game.isWon() && !game.isDraw()) {
            String command = view.input();
            OxonoParser validCommand = findCommand(command);
            if (validCommand != null) {
                try {
                    execute(validCommand, command);
                } catch (OxonoException e) {
                    System.out.println(e.getMessage());
                }
            } else {
                System.out.println("Invalid command");
            }
        }
    }

    private OxonoParser findCommand(String command) {
        for (OxonoParser c : OxonoParser.values()) {
            if (c.matches(command)) {
                return c;
            }
        }
        return null;
    }

    private void execute(OxonoParser action, String command) {
        Pattern pattern = Pattern.compile(action.getRegex());
        Matcher matcher = pattern.matcher(command);
        if (matcher.matches()) {
            switch (action) {
                case AI_MOVE:
                    game.playSmartPlayerTurn();
                    break;
                case MOVE_TOTEM:
                    handleTotemMove(matcher);
                    break;
                case PLACE_PAWN:
                    handlePlacePawn(matcher);
                    break;
                case SHOW_MOVES:
                    Mark movesMark = Mark.valueOf(matcher.group(1));
                    view.displayMoves(game, movesMark);
                    break;
                case SHOW_PLACEMENTS:
                    Mark placementsMark = Mark.valueOf(matcher.group(1));
                    view.displayPlacements(game, placementsMark);
                    break;
                case UNDO:
                    game.undo();
                    break;
                case REDO:
                    game.redo();
                    break;
                case GIVE_UP:
                    game.giveUp();
                    break;
                case HELP:
                    view.displayHelp();
                    break;
                case QUIT:
                    System.exit(0);
            }
        }
    }

    private void handlePlacePawn(Matcher matcher) {
        if (game.getCurrentPlayerStrategy() instanceof HumanStrategy) {
            int pawnRow = Integer.parseInt(matcher.group(1));
            int pawnCol = Integer.parseInt(matcher.group(2));
            game.playPawn(new Position(pawnRow, pawnCol));
        }
    }

    private void handleTotemMove(Matcher matcher) {
        if (game.getCurrentPlayerStrategy() instanceof HumanStrategy) {
            Mark totemMark = Mark.valueOf(matcher.group(1));
            int toRow = Integer.parseInt(matcher.group(2));
            int toCol = Integer.parseInt(matcher.group(3));
            game.playTotem(totemMark, new Position(toRow, toCol));
        }
    }

    public PlayerStrategies choosePlayerStrategy() {
        PlayerStrategies[] strategies = PlayerStrategies.values();

        System.out.println("Choose a player strategy:");
        for (int i = 0; i < strategies.length; i++) {
            System.out.println(i + ": " + strategies[i]);
        }

        int choice = -1;
        while (choice < 0 || choice >= strategies.length) {
            String input = view.input("Enter a number between 0 and " + (strategies.length - 1) + ": ");
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }

        return strategies[choice];
    }
}
