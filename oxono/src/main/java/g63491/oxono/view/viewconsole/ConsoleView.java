package g63491.oxono.view.viewconsole;

import g63491.oxono.model.model.*;
import g63491.oxono.model.observer.GameEvent;
import g63491.oxono.model.observer.Observer;

import java.util.List;
import java.util.Scanner;

public class ConsoleView implements Observer {
    private final Scanner IN = new Scanner(System.in);

    public String input() {
        return this.input("Enter command: ");
    }

    public String input(String message) {
        System.out.print(message);
        return IN.nextLine();
    }

    public void displayBoard(Game game) {
        int size = game.size();
        for (int row = 0; row < size; row++) {
            System.out.println("+---".repeat(size) + "+");
            for (int col = 0; col < size; col++) {
                Position pos = new Position(row, col);
                Piece piece = game.getPiece(pos);
                if (piece != null) {
                    System.out.print("| " + piece + " ");
                } else {
                    System.out.print("|   ");
                }
            }
            System.out.println("|");
        }
        System.out.println("+---".repeat(size) + "+");
        displayPawns(game, PawnColor.PINK);
        displayPawns(game, PawnColor.BLACK);
        displayEmptySquares(game);
    }

    private void displayEmptySquares(Game game) {
        System.out.println("There's " + game.getEmptySquares() + " empty squares left");
    }

    private void displayPawns(Game game, PawnColor pawnColor) {
        for (Mark mark : Mark.values()) {
            List<Pawn> pawns = game.getPawns(pawnColor, mark);
            for (Pawn pawn : pawns) {
                System.out.print(pawn + " ");
            }
        }
        System.out.println();
        System.out.println("-".repeat(20));
    }


    public void displayMoves(Game game, Mark mark) {
        System.out.println("-".repeat(20));
        System.out.println("Moves of Totem: " + mark);
        List<Position> moves = game.getValidMoves(mark);
        for (Position pos : moves) {
            System.out.println(pos);
        }
        System.out.println("-".repeat(20));
    }

    public void displayPlacements(Game game, Mark mark) {
        System.out.println("-".repeat(20));
        System.out.println("Placements of Totem: " + mark);
        List<Position> placements = game.getValidPiecePlacements(mark);
        for (Position pos : placements) {
            System.out.println(pos);
        }
        System.out.println("-".repeat(20));
    }

    private void displayGameWon(PawnColor winnerColor) {
        System.out.println("The game is won !");
        System.out.println("Player: " + winnerColor.name() + " is the winner");
    }

    private void displayGameDraw() {
        System.out.println("It's a draw. No player has pawn left");
    }

    public void displayHelp() {
        System.out.println("Available Commands:");
        System.out.println("-------------------");

        System.out.println("1. Move Totem:");
        System.out.println("   Command: move totem <mark> <toRow> <toCol>");
        System.out.println("   Example: move totem X 2 3");
        System.out.println();

        System.out.println("2. Place Pawn:");
        System.out.println("   Command: place pawn <pawnRow> <pawnCol>");
        System.out.println("   Example: place pawn 2 2");
        System.out.println();

        System.out.println("3. Show moves of Totem:");
        System.out.println("   Command: show moves <mark>");
        System.out.println("   Example: show moves X");
        System.out.println();

        System.out.println("4. Show placements from Totem:");
        System.out.println("   Command: show placements <mark>");
        System.out.println("   Example: show placements X");
        System.out.println();

        System.out.println("5. Show pawns from Player:");
        System.out.println("   Command: show pawns <color>");
        System.out.println("   Example: show pawns PINK");
        System.out.println();

        System.out.println("6. Undo:");
        System.out.println("   Command: undo");
        System.out.println("   Undo the last move.");
        System.out.println();

        System.out.println("7. Redo:");
        System.out.println("   Command: redo");
        System.out.println("   Redo the last move.");
        System.out.println();

        System.out.println("8. Give up:");
        System.out.println("   Command: giveup");
        System.out.println("   Give up the game.");
        System.out.println();

        System.out.println("9. Quit:");
        System.out.println("   Command: quit");
        System.out.println("   Exits the program.");
    }

    @Override
    public void update(Game game, GameEvent event) {
        switch (event.getEvent()) {
            case MOVE_TOTEM, PLACE_PAWN, GAME_START, UNDO_PAWN, UNDO_TOTEM, REDO_PAWN, REDO_TOTEM -> displayBoard(game);
            case WIN, GIVE_UP -> {
                displayGameWon(game.getCurrentPlayerColor());
                displayBoard(game);
            }
            case DRAW -> {
                displayGameDraw();
                displayBoard(game);
            }
        }
    }


}
