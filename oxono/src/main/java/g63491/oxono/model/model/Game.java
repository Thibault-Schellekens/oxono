package g63491.oxono.model.model;

import g63491.oxono.model.command.PlacePawnCommand;
import g63491.oxono.model.command.PlayTotemCommand;
import g63491.oxono.model.command.Command;
import g63491.oxono.model.command.CommandManager;
import g63491.oxono.model.exception.OxonoException;
import g63491.oxono.model.observer.GameEvent;
import g63491.oxono.model.observer.Observable;
import g63491.oxono.model.observer.ObservableEvent;
import g63491.oxono.model.observer.Observer;
import g63491.oxono.model.strategy.*;

import java.util.*;

/**
 * Class representing the game logic and state.
 * Implements the Observable interface to notify observers of game events.
 */
public class Game implements Observable {
    private GameSettings settings;
    private Board board;
    private final Map<PawnColor, Player> players;
    private final Map<Mark, Totem> totems;
    private final List<Observer> observers;
    private final CommandManager invoker;
    private Player currentPlayer;
    private Mark lastMovedMark;
    private boolean isDraw;
    private boolean isWon;

    /**
     * Constructs a new Game instance.
     */
    public Game() {
        players = new EnumMap<>(PawnColor.class);
        totems = new EnumMap<>(Mark.class);
        invoker = new CommandManager();
        observers = new ArrayList<>();
    }

    /**
     * Starts the game with the specified settings.
     *
     * @param settings The settings for the game.
     * @throws OxonoException if the game cannot be started.
     */
    public void start(GameSettings settings) {
        this.settings = settings;
        this.board = new Board(settings.getSize());
        initializeTotems();
        initializePlayers(settings.getPlayerStrategies());
        GameEvent event = new GameEvent(ObservableEvent.GAME_START)
                .addData("currentPlayerColor", currentPlayer.getColor())
                .addData("totemXPosition", board.getTotemPosition(Mark.X))
                .addData("totemOPosition", board.getTotemPosition(Mark.O))
                .addData("totemX", totems.get(Mark.X))
                .addData("totemO", totems.get(Mark.O));
        notifyObservers(event);
    }

    /**
     * Handles the give up action by the current player.
     *
     * @throws OxonoException if the game is already won.
     */
    public void giveUp() {
        if (!isWon && !isDraw) {
            isWon = true;
            switchPlayer();
            notifyObservers(new GameEvent(ObservableEvent.GIVE_UP).addData("currentPlayerColor", currentPlayer.getColor()));
        }
    }

    /**
     * Retrieves the size of the game board.
     *
     * @return The size of the game board.
     */
    public int size() {
        return settings.getSize();
    }

    /**
     * Retrieves the piece at the specified position.
     *
     * @param pos The position on the board.
     * @return The piece at the specified position.
     * @throws OxonoException if the position is out of bounds.
     */
    public Piece getPiece(Position pos) {
        return board.getPiece(pos);
    }

    /**
     * Checks if the game is won.
     *
     * @return True if the game is won, false otherwise.
     */
    public boolean isWon() {
        return isWon;
    }

    /**
     * Checks if the game is a draw.
     *
     * @return True if the game is a draw, false otherwise.
     */
    public boolean isDraw() {
        return isDraw;
    }

    /**
     * Retrieves the color of the current player.
     *
     * @return The color of the current player.
     */
    public PawnColor getCurrentPlayerColor() {
        return currentPlayer.getColor();
    }

    /**
     * Retrieves the strategy of the current player.
     *
     * @return The strategy of the current player.
     */
    public PlayerStrategy getCurrentPlayerStrategy() {
        return currentPlayer.getStrategy();
    }

    /**
     * Retrieves the strategy of the player with the specified color.
     *
     * @param color The color of the player.
     * @return The strategy of the player with the specified color.
     */
    public PlayerStrategy getPlayerStrategy(PawnColor color) {
        return players.get(color).getStrategy();
    }

    /**
     * Retrieves the last moved mark.
     *
     * @return The last moved mark.
     */
    public Mark getLastMovedMark() {
        return lastMovedMark;
    }

    /**
     * Retrieves the valid moves for the specified mark.
     *
     * @param mark The mark to check for valid moves.
     * @return A list of valid moves for the specified mark.
     */
    public List<Position> getValidMoves(Mark mark) {
        return Collections.unmodifiableList(board.validPlacements(board.getTotemPosition(mark), true));
    }

    /**
     * Retrieves the valid piece placements for the specified mark.
     *
     * @param mark The mark to check for valid piece placements.
     * @return A list of valid piece placements for the specified mark.
     */
    public List<Position> getValidPiecePlacements(Mark mark) {
        return Collections.unmodifiableList(board.validPlacements(board.getTotemPosition(mark), false));
    }

    /**
     * Retrieves the pawns of the specified color and mark.
     *
     * @param pawnColor The color of the pawns.
     * @param mark      The mark of the pawns.
     * @return A list of pawns with the specified color and mark.
     */
    public List<Pawn> getPawns(PawnColor pawnColor, Mark mark) {
        return players.get(pawnColor).getPawns(mark);
    }

    /**
     * Checks if an undo action can be performed.
     *
     * @return True if an undo action can be performed, false otherwise.
     */
    public boolean canUndo() {
        return invoker.canUndo();
    }

    /**
     * Checks if a redo action can be performed.
     *
     * @return True if a redo action can be performed, false otherwise.
     */
    public boolean canRedo() {
        return invoker.canRedo();
    }

    /**
     * Retrieves the number of empty squares on the board.
     *
     * @return The number of empty squares on the board.
     */
    public int getEmptySquares() {
        return board.getAllEmptyPositions().size();
    }

    /**
     * Initializes the totems on the board.
     */
    private void initializeTotems() {
        for (Mark mark : Mark.values()) {
            totems.put(mark, new Totem(mark));
        }
        board.placeTotem(totems.get(Mark.X), new Position(size() / 2 - 1, size() / 2 - 1));
        board.placeTotem(totems.get(Mark.O), new Position(size() / 2 + size() % 2, size() / 2 + size() % 2));
    }

    /**
     * Initializes the players with the specified strategies.
     *
     * @param strategies The strategies for the players.
     */
    private void initializePlayers(PlayerStrategies strategies) {
        players.put(PawnColor.PINK, new Player(PawnColor.PINK));
        players.put(PawnColor.BLACK, new Player(PawnColor.BLACK));
        PlayerStrategy strategy1 = switch (strategies) {
            case HUMAN_VS_HUMAN, HUMAN_VS_RANDOM, HUMAN_VS_STRONG -> new HumanStrategy();
            case RANDOM_VS_STRONG -> new RandomStrategy();
        };
        PlayerStrategy strategy2 = switch (strategies) {
            case HUMAN_VS_HUMAN -> new HumanStrategy();
            case HUMAN_VS_RANDOM -> new RandomStrategy();
            case HUMAN_VS_STRONG, RANDOM_VS_STRONG -> settings.getSize() == 6 ?
                    new NegamaxImproved(players.get(PawnColor.PINK), players.get(PawnColor.BLACK))
                    : new NegamaxStrategy(players.get(PawnColor.PINK), players.get(PawnColor.BLACK));
        };
        players.get(PawnColor.PINK).setStrategy(strategy1);
        players.get(PawnColor.BLACK).setStrategy(strategy2);
        currentPlayer = players.get(PawnColor.PINK);
    }

    /**
     * Handles the action of playing a totem.
     *
     * @param mark  The mark of the totem.
     * @param toPos The position to move the totem to.
     * @throws OxonoException if the move is invalid.
     */
    public void playTotem(Mark mark, Position toPos) {
        if (!isWon && !isDraw) {
            if (lastMovedMark != null) {
                throw new OxonoException("A pawn must move after a totem moves.");
            }
            if (!currentPlayer.hasPawn(mark)) {
                throw new OxonoException("No pawn with this mark left: " + mark);
            }
            Totem totem = totems.get(mark);
            Position fromPos = board.getTotemPosition(mark);
            invoker.do_(new PlayTotemCommand(board, totem, board.getTotemPosition(mark), toPos));
            lastMovedMark = mark;

            GameEvent event = new GameEvent(ObservableEvent.MOVE_TOTEM)
                    .addData("fromPosition", fromPos)
                    .addData("toPosition", toPos)
                    .addData("totem", totem);
            notifyObservers(event);
        }
    }

    /**
     * Handles the action of playing a pawn.
     *
     * @param pawnPos The position to place the pawn.
     * @throws OxonoException if the placement is invalid.
     */
    public void playPawn(Position pawnPos) {
        if (!isWon && !isDraw) {
            if (lastMovedMark == null) {
                throw new OxonoException("A totem must move before a pawn placement");
            }
            Pawn pawn = currentPlayer.getPawn(lastMovedMark).orElse(null);
            if (pawn == null) {
                throw new OxonoException("No pawn with this mark left: " + lastMovedMark);
            }
            invoker.do_(new PlacePawnCommand(board, pawnPos, pawn, currentPlayer));

            GameEvent event = handleInsertPawn(pawnPos, pawn);
            notifyObservers(event);
        }
    }

    /**
     * Handles the insertion of a pawn and creates the corresponding game event.
     *
     * @param pawnPos The position of the pawn.
     * @param pawn    The pawn being inserted.
     * @return The game event for the pawn insertion.
     */
    private GameEvent handleInsertPawn(Position pawnPos, Pawn pawn) {
        GameEvent event;
        if (isWon(currentPlayer.getColor(), lastMovedMark, pawnPos)) {
            isWon = true;
            event = new GameEvent(ObservableEvent.WIN)
                    .addData("currentPlayerColor", currentPlayer.getColor());
        } else if (isGameDraw()) {
            isDraw = true;
            event = new GameEvent(ObservableEvent.DRAW);
        } else {
            lastMovedMark = null;
            switchPlayer();
            event = new GameEvent(ObservableEvent.PLACE_PAWN)
                    .addData("currentPlayerColor", currentPlayer.getColor());
        }
        event.addData("pawnPosition", pawnPos).addData("pawn", pawn);
        return event;
    }

    /**
     * Plays the turn for a smart player.
     *
     * @throws OxonoException if the current player is human.
     */
    public void playSmartPlayerTurn() {
        if (currentPlayer.getStrategy() instanceof HumanStrategy) {
            throw new OxonoException("Current player is human.");
        }
        Move smartPlayerAction = currentPlayer.getAction(board);
        playTotem(smartPlayerAction.mark(), smartPlayerAction.to());
        playPawn(smartPlayerAction.pawnPos());
    }

    /**
     * Checks if the game is a draw.
     *
     * @return True if the game is a draw, false otherwise.
     */
    private boolean isGameDraw() {
        return players.values().stream().noneMatch(Player::hasPawn);
    }

    /**
     * Checks if the game is won by the specified player.
     *
     * @param pawnColor The color of the player.
     * @param mark      The mark of the player.
     * @param pos       The position of the last move.
     * @return True if the game is won, false otherwise.
     */
    private boolean isWon(PawnColor pawnColor, Mark mark, Position pos) {
        return board.checkWin(mark, pawnColor, pos);
    }

    /**
     * Switches the current player to the other player.
     */
    private void switchPlayer() {
        currentPlayer = currentPlayer.getColor() == PawnColor.PINK ?
                players.get(PawnColor.BLACK) : players.get(PawnColor.PINK);
    }

    /**
     * Undoes the last action.
     */
    public void undo() {
        if (!isWon && !isDraw) {
            Command command = invoker.undo();
            if (command != null) {
                GameEvent event = createUndoEvent(command);
                notifyObservers(event);
            }
        }
    }

    /**
     * Redoes the last undone action.
     */
    public void redo() {
        if (!isWon && !isDraw) {
            Command command = invoker.redo();
            if (command != null) {
                GameEvent event = createRedoEvent(command);
                notifyObservers(event);
            }
        }
    }

    /**
     * Creates a game event for undoing a command.
     *
     * @param command The command to undo.
     * @return The game event for the undo action.
     */
    private GameEvent createUndoEvent(Command command) {
        if (command instanceof PlacePawnCommand commandPawn) {
            lastMovedMark = invoker.getUndoPeek().getMovedMark();
            switchPlayer();
            return createUndoPawnEvent(commandPawn);
        } else if (command instanceof PlayTotemCommand commandTotem) {
            GameEvent event = createUndoTotemEvent(commandTotem);
            lastMovedMark = null;
            return event;
        }
        return null;
    }

    /**
     * Creates a game event for redoing a command.
     *
     * @param command The command to redo.
     * @return The game event for the redo action.
     */
    private GameEvent createRedoEvent(Command command) {
        if (command instanceof PlayTotemCommand commandTotem) {
            lastMovedMark = commandTotem.getMovedMark();
            return createRedoTotemEvent(commandTotem);
        } else if (command instanceof PlacePawnCommand commandPawn) {
            switchPlayer();
            lastMovedMark = null;
            return createRedoPawnEvent(commandPawn);
        }
        return null;
    }

    /**
     * Creates a game event for undoing a pawn placement.
     *
     * @param commandPawn The command for the pawn placement.
     * @return The game event for the undo action.
     */
    private GameEvent createUndoPawnEvent(PlacePawnCommand commandPawn) {
        return new GameEvent(ObservableEvent.UNDO_PAWN)
                .addData("currentPlayerColor", currentPlayer.getColor())
                .addData("lastMovedMark", lastMovedMark)
                .addData("totemPosition", board.getTotemPosition(lastMovedMark))
                .addData("totem", totems.get(lastMovedMark))
                .addData("pawnPosition", commandPawn.getPosition());
    }

    /**
     * Creates a game event for undoing a totem move.
     *
     * @param commandTotem The command for the totem move.
     * @return The game event for the undo action.
     */
    private GameEvent createUndoTotemEvent(PlayTotemCommand commandTotem) {
        return new GameEvent(ObservableEvent.UNDO_TOTEM)
                .addData("oldPosition", board.getTotemPosition(lastMovedMark))
                .addData("toPosition", commandTotem.getToPos())
                .addData("totem", totems.get(lastMovedMark));
    }

    /**
     * Creates a game event for redoing a totem move.
     *
     * @param commandTotem The command for the totem move.
     * @return The game event for the redo action.
     */
    private GameEvent createRedoTotemEvent(PlayTotemCommand commandTotem) {
        return new GameEvent(ObservableEvent.REDO_TOTEM)
                .addData("oldPosition", commandTotem.getOldPos())
                .addData("toPosition", board.getTotemPosition(lastMovedMark))
                .addData("totem", totems.get(lastMovedMark));
    }

    /**
     * Creates a game event for redoing a pawn placement.
     *
     * @param commandPawn The command for the pawn placement.
     * @return The game event for the redo action.
     */
    private GameEvent createRedoPawnEvent(PlacePawnCommand commandPawn) {
        return new GameEvent(ObservableEvent.REDO_PAWN)
                .addData("pawn", commandPawn.getPawn())
                .addData("pawnPosition", commandPawn.getPosition())
                .addData("currentPlayerColor", currentPlayer.getColor());
    }

    /**
     * Registers an observer to the game.
     *
     * @param o The observer to register.
     */
    @Override
    public void registerObserver(Observer o) {
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }

    /**
     * Removes an observer from the game.
     *
     * @param o The observer to remove.
     */
    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    /**
     * Notifies all registered observers of a game event.
     *
     * @param event The game event to notify observers of.
     */
    @Override
    public void notifyObservers(GameEvent event) {
        for (Observer observer : observers) {
            observer.update(this, event);
        }
    }
}