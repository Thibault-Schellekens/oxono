package g63491.oxono.model.strategy;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Class responsible for tracking and managing game statistics for the Oxono game.
 */
public class Statistics implements Serializable {
    private static final String STATS_DIRECTORY = "src/main/resources/stats";
    private int totalGames;
    private int gamesWon;
    private int gamesDraw;
    private int gamesLost;
    private int totalMoves;
    private long totalRecursiveCalls;
    private double averageMovesPerGame;
    private double averageRecursiveCallsPerMove;
    private LocalDateTime timestamp;
    private long totalExecutionTime;
    private double averageTimePerMove;

    /**
     * Constructs a new Statistics instance and initializes the stats directory.
     */
    public Statistics() {
        reset();
        initializeStatsDirectory();
    }

    /**
     * Initializes the directory for storing statistics files.
     */
    private void initializeStatsDirectory() {
        try {
            Files.createDirectories(Paths.get(STATS_DIRECTORY));
        } catch (IOException e) {
            System.err.println("Error creating stats directory: " + e.getMessage());
        }
    }

    /**
     * Resets all statistics to their initial values.
     */
    public void reset() {
        totalGames = 0;
        gamesWon = 0;
        gamesDraw = 0;
        gamesLost = 0;
        totalMoves = 0;
        totalRecursiveCalls = 0;
        totalExecutionTime = 0;
        averageMovesPerGame = 0.0;
        averageRecursiveCallsPerMove = 0.0;
        averageTimePerMove = 0.0;
        timestamp = LocalDateTime.now();
    }

    /**
     * Updates the statistics with the results of a game.
     *
     * @param isWin Whether the game was won.
     * @param isDraw Whether the game was a draw.
     * @param isLost Whether the game was lost.
     * @param moves The number of moves made in the game.
     * @param recursiveCalls The number of recursive calls made during the game.
     * @param executionTime The total execution time of the game in milliseconds.
     */
    public void updateStats(boolean isWin, boolean isDraw, boolean isLost, int moves, long recursiveCalls, long executionTime) {
        totalGames++;
        if (isWin) gamesWon++;
        if (isDraw) gamesDraw++;
        if (isLost) gamesLost++;
        totalMoves += moves;
        totalRecursiveCalls += recursiveCalls;
        totalExecutionTime += executionTime;

        averageMovesPerGame = (double) totalMoves / totalGames;
        averageRecursiveCallsPerMove = (double) totalRecursiveCalls / totalMoves;
        averageTimePerMove = (double) totalExecutionTime / totalMoves;
    }

    /**
     * Saves the statistics to a file with the specified base filename.
     *
     * @param baseFilename The base filename for the statistics file.
     */
    public void saveToFile(String baseFilename) {
        String summaryPath = Paths.get(STATS_DIRECTORY, baseFilename + "_summary.txt").toString();

        try {
            // Save summary stats in a human-readable format
            try (PrintWriter writer = new PrintWriter(new FileWriter(summaryPath))) {
                writer.println("Game Statistics Summary");
                writer.println("Generated at: " + timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                writer.println("----------------------------------------");
                writer.println("Total Games Played: " + totalGames);
                writer.println("Games Won: " + gamesWon);
                writer.println("Games Draw: " + gamesDraw);
                writer.println("Games lost: " + gamesLost);
                writer.printf("Win Rate: %.2f%%%n", (double) gamesWon / totalGames * 100);
                writer.println("Total Moves: " + totalMoves);
                writer.printf("Average Moves per Game: %.2f%n", averageMovesPerGame);
                writer.println("Total Recursive Calls: " + totalRecursiveCalls);
                writer.printf("Average Recursive Calls per Move: %.2f%n", averageRecursiveCallsPerMove);
                writer.println("Total Execution Time: " + totalExecutionTime + " ms");
                writer.printf("Average Time per Move: %.2f ms%n", averageTimePerMove);
            }

            System.out.println("Statistics saved to: " + STATS_DIRECTORY);

        } catch (IOException e) {
            System.err.println("Error saving statistics: " + e.getMessage());
        }
    }

    // Getters

    /**
     * Returns the total number of games played.
     *
     * @return The total number of games played.
     */
    public int getTotalGames() { return totalGames; }

    /**
     * Returns the total number of games won.
     *
     * @return The total number of games won.
     */
    public int getGamesWon() { return gamesWon; }

    /**
     * Returns the total number of games drawn.
     *
     * @return The total number of games drawn.
     */
    public int getGamesDraw() { return gamesDraw; }

    /**
     * Returns the win rate as a percentage.
     *
     * @return The win rate as a percentage.
     */
    public double getWinRate() { return (double) gamesWon / totalGames * 100; }

    /**
     * Returns the average number of moves per game.
     *
     * @return The average number of moves per game.
     */
    public double getAverageMovesPerGame() { return averageMovesPerGame; }

    /**
     * Returns the average number of recursive calls per move.
     *
     * @return The average number of recursive calls per move.
     */
    public double getAverageRecursiveCallsPerMove() { return averageRecursiveCallsPerMove; }

    /**
     * Returns the average time per move in milliseconds.
     *
     * @return The average time per move in milliseconds.
     */
    public double getAverageTimePerMove() { return averageTimePerMove; }
}