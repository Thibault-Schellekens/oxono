package g63491.oxono.model.model;

import g63491.oxono.model.exception.OxonoException;

/**
 * Class representing the settings for the game.
 * It includes the size of the game board and the strategies for the players.
 */
public class GameSettings {
    /**
     * The size of the game board.
     */
    private int size;

    /**
     * The strategies for the players.
     */
    private PlayerStrategies playerStrategies;

    /**
     * Constructs a GameSettings object with the specified size and player strategies.
     *
     * @param size The size of the game board.
     * @param playerStrategies The strategies for the players.
     */
    public GameSettings(int size, PlayerStrategies playerStrategies) {
        setSize(size);
        this.playerStrategies = playerStrategies;
    }

    /**
     * Constructs a GameSettings object with default settings.
     * The default size is 6 and the default player strategies are HUMAN_VS_HUMAN.
     */
    public GameSettings() {
        this(6, PlayerStrategies.HUMAN_VS_HUMAN);
    }

    /**
     * Retrieves the size of the game board.
     *
     * @return The size of the game board.
     */
    public int getSize() {
        return size;
    }

    /**
     * Retrieves the strategies for the players.
     *
     * @return The strategies for the players.
     */
    public PlayerStrategies getPlayerStrategies() {
        return playerStrategies;
    }

    /**
     * Sets the size of the game board.
     * The size must be between 6 and 10, inclusive.
     *
     * @param size The size of the game board.
     * @throws OxonoException if the size is not between 6 and 10.
     */
    private void setSize(int size) {
        if (size < 6 || size > 10) {
            throw new OxonoException("Size must be between 6 and 10, size: " + size);
        }
        this.size = size;
    }
}
