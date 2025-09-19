package g63491.oxono.model.observer;

/**
 * Enum representing the various observable events in the Oxono game.
 */
public enum ObservableEvent {
    /**
     * Event indicating the start of the game.
     */
    GAME_START,

    /**
     * Event indicating a totem has been moved.
     */
    MOVE_TOTEM,

    /**
     * Event indicating a pawn has been placed.
     */
    PLACE_PAWN,

    /**
     * Event indicating an undo action for a pawn placement.
     */
    UNDO_PAWN,

    /**
     * Event indicating an undo action for a totem move.
     */
    UNDO_TOTEM,

    /**
     * Event indicating a redo action for a pawn placement.
     */
    REDO_PAWN,

    /**
     * Event indicating a redo action for a totem move.
     */
    REDO_TOTEM,

    /**
     * Event indicating a win condition has been met.
     */
    WIN,

    /**
     * Event indicating the game has ended in a draw.
     */
    DRAW,

    /**
     * Event indicating a player has given up.
     */
    GIVE_UP;
}