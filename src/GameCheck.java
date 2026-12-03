public class GameCheck {
    public static void main(String[] args) {
        GameState game = new GameState();

        // Columns are numbered 0-6 internally.
        int[] moves = {0, 1, 0, 1, 0, 1, 0};

        for (int column : moves) {
            int player = game.getCurrentPlayer();
            int row = game.play(column);

            System.out.printf(
                "Player %d -> column %d, row %d%n",
                player, column, row
            );
        }

        if (game.getWinner() != 1 || !game.isGameOver()) {
            throw new AssertionError("Expected player 1 to win.");
        }

        try {
            game.play(2);
            throw new AssertionError("A move after victory was accepted.");
        } catch (IllegalStateException expected) {
            System.out.println("Moves after victory are correctly rejected.");
        }

        System.out.println("PASS: player 1 wins vertically.");
    }
}