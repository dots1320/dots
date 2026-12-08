package cn.edu.gtiit.game2048;

import java.util.Scanner;

/**
 * Command-line interface for the 2048 game.
 *
 * <p>Reads moves from standard input (W, A, S, D, or Q to quit), applies them to the
 * board and, after every move that changed the board, adds a random tile.
 */
public class MainCLI {

    private final Board board;
    private final Scanner scanner;

    /**
     * Creates a game on the given board, reading moves from the given scanner.
     *
     * @param board   the board to play on
     * @param scanner the source of the player's moves
     */
    public MainCLI(Board board, Scanner scanner) {
        this.board = board;
        this.scanner = scanner;
    }

    /**
     * Runs the game loop until the player quits, loses, or the input ends.
     */
    public void play() {
        System.out.println("=== 2048 ===");
        System.out.println("Controls: W (up), A (left), S (down), D (right), Q (quit)");
        boolean winAnnounced = false;
        while (true) {
            System.out.println();
            System.out.print(board);
            System.out.println("Highest tile: " + board.getMaxValue());

            if (board.isWinningBoard() && !winAnnounced) {
                System.out.println("You reached " + Board.WINNING_VALUE + "! You may keep playing.");
                winAnnounced = true;
            }
            if (board.isLosingBoard()) {
                System.out.println("Game over! No moves left. Final score: " + board.getScore());
                return;
            }

            System.out.print("Your move: ");
            if (!scanner.hasNextLine()) {
                System.out.println();
                System.out.println("Bye! Final score: " + board.getScore());
                return;
            }
            String input = scanner.nextLine().trim().toUpperCase();
            Board.Direction direction;
            switch (input) {
                case "W" -> direction = Board.Direction.UP;
                case "A" -> direction = Board.Direction.LEFT;
                case "S" -> direction = Board.Direction.DOWN;
                case "D" -> direction = Board.Direction.RIGHT;
                case "Q" -> {
                    System.out.println("Thanks for playing! Final score: " + board.getScore());
                    return;
                }
                default -> {
                    System.out.println("Invalid input. Use W, A, S, D, or Q.");
                    continue;
                }
            }

            if (board.move(direction)) {
                board.addRandomTile();
            } else {
                System.out.println("Nothing moved. Try another direction.");
            }
        }
    }

    /**
     * Starts a game on a new 4 x 4 board.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        new MainCLI(new Board(), new Scanner(System.in)).play();
    }
}
