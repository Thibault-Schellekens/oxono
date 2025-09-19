package g63491.oxono.model.model;

/**
 * Enumeration representing different player strategies for a game.
 *
 */
public enum PlayerStrategies {
    /**
     * Represents a player strategy where both players are humans.
     */
    HUMAN_VS_HUMAN,
    /**
     * Represents a strategy where a human player competes against a player
     * employing random moves.
     */
    HUMAN_VS_RANDOM,
    /**
     * Represents a player strategy where a human competes against a strong AI opponent.
     */
    HUMAN_VS_STRONG,
    /**
     * Represents a player strategy where a random strategy player competes against a strong strategy player.
     */
    RANDOM_VS_STRONG;
}
