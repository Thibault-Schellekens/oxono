package g63491.oxono.model.strategy;

import g63491.oxono.model.model.Game;
import g63491.oxono.model.model.GameSettings;
import g63491.oxono.model.model.PawnColor;
import g63491.oxono.model.model.PlayerStrategies;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Class responsible for running parallel game simulations and collecting statistics.
 */
public class MainStatParallel {
    private final Statistics stats;
    private final AtomicInteger gamesCompleted;

    /**
     * Constructs a MainStatParallel instance and initializes statistics and gamesCompleted counter.
     */
    public MainStatParallel() {
        this.stats = new Statistics();
        this.gamesCompleted = new AtomicInteger(0);
    }

    /**
     * Main method to start the parallel game simulations.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        int numGames = 100;

        System.out.println("Starting parallel game simulations...");
        System.out.println("============================");

        MainStatParallel mainStat = new MainStatParallel();
        mainStat.generateGamesParallel(numGames);
        System.out.println("-------------------------");
    }

    /**
     * Record to store the result of a game.
     *
     * @param moves Number of moves in the game.
     * @param recursiveCalls Number of recursive calls made during the game.
     * @param gameTime Time taken to complete the game.
     * @param isWon Whether the game was won.
     * @param isDraw Whether the game was a draw.
     * @param isLost Whether the game was lost.
     */
    private record GameResult(int moves, long recursiveCalls, long gameTime, boolean isWon, boolean isDraw,
                              boolean isLost) {
    }

    /**
     * Callable task to simulate a single game and return the result.
     */
    private class GameTask implements Callable<GameResult> {
        private final int gameNumber;
        private final int totalGames;

        /**
         * Constructs a GameTask instance.
         *
         * @param gameNumber The number of the game being simulated.
         * @param totalGames The total number of games to be simulated.
         */
        public GameTask(int gameNumber, int totalGames) {
            this.gameNumber = gameNumber;
            this.totalGames = totalGames;
        }

        /**
         * Simulates a game and returns the result.
         *
         * @return The result of the game.
         */
        @Override
        public GameResult call() {
            Game game = new Game();
            GameSettings settings = new GameSettings(10, PlayerStrategies.RANDOM_VS_STRONG);
            game.start(settings);
            NegamaxImproved negamaxStrategy = (NegamaxImproved) game.getPlayerStrategy(PawnColor.BLACK);

            int movesThisGame = 0;
            long startTime = System.currentTimeMillis();

            while (!game.isWon() && !game.isDraw()) {
                game.playSmartPlayerTurn();
                movesThisGame++;
            }

            long gameTime = System.currentTimeMillis() - startTime;
            long recursiveCallsThisGame = negamaxStrategy.getRecursive_calls();

            boolean isWon = false;
            boolean isLost = false;

            if (game.isWon()) {
                isWon = game.getCurrentPlayerColor() == PawnColor.BLACK;
                isLost = !isWon;
            }

            int completed = gamesCompleted.incrementAndGet();
            synchronized (System.out) {
                System.out.printf("\rProgress: %d/%d games completed (%.1f%%)",
                        completed, totalGames, (completed * 100.0) / totalGames);
            }

            return new GameResult(movesThisGame, recursiveCallsThisGame,
                    gameTime, isWon, game.isDraw(), isLost);
        }
    }

    /**
     * Generates the specified number of games in parallel and collects statistics.
     *
     * @param number The number of games to simulate.
     */
    public void generateGamesParallel(int number) {
        stats.reset();
        gamesCompleted.set(0);

        int processors = Runtime.getRuntime().availableProcessors();

        ExecutorService executor = Executors.newFixedThreadPool(processors);
        List<Future<GameResult>> futures = new ArrayList<>();

        System.out.printf("Running %d games using %d threads...\n", number, processors);

        for (int i = 0; i < number; i++) {
            futures.add(executor.submit(new GameTask(i + 1, number)));
        }

        long totalMovesAllGames = 0;
        long totalTimeAllGames = 0;
        long totalRecursiveCallsAllGames = 0;

        try {
            for (Future<GameResult> future : futures) {
                GameResult result = future.get();
                totalMovesAllGames += result.moves;
                totalTimeAllGames += result.gameTime;
                totalRecursiveCallsAllGames += result.recursiveCalls;

                stats.updateStats(result.isWon, result.isDraw, result.isLost,
                        result.moves, result.recursiveCalls, result.gameTime);
            }
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error during game execution: " + e.getMessage());
        } finally {
            executor.shutdown();
        }

        System.out.println("\n\nOverall Statistics:");
        System.out.printf("Average moves per game: %.2f\n", totalMovesAllGames / (double) number);
        System.out.printf("Average time per game: %.2f seconds\n", totalTimeAllGames / (number * 1000.0));
        System.out.printf("Average recursive calls per game: %.2f\n",
                totalRecursiveCallsAllGames / (double) number);

        String filename = "game_stats_parallel";
        stats.saveToFile(filename);

        System.out.print("\nFinal Summary:\n");
        System.out.printf("Win Rate: %.2f%%\n", stats.getWinRate());
        System.out.printf("Average Moves: %.2f\n", stats.getAverageMovesPerGame());
        System.out.printf("Average Time/Move: %.2f ms\n", stats.getAverageTimePerMove());

    }
}