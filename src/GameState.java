public class GameState {
    public static final int ROWS = 6;
    public static final int COLUMNS = 7;

    // 0 = empty, 1 = red, 2 = yellow
    private final int[][] board = new int[ROWS][COLUMNS];

    private int currentPlayer = 1;
    private int winner = 0;
    private int moveCount = 0;

    public int getCell(int row, int column) {
        return board[row][column];
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public int getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return winner == 0 && moveCount == ROWS * COLUMNS;
    }

    public boolean isGameOver() {
        return winner != 0 || isDraw();
    }

    // Returns the landing row. Invalid moves leave the state unchanged.
    public int play(int column) {
        if (isGameOver()) {
            throw new IllegalStateException("The game is over.");
        }

        if (column < 0 || column >= COLUMNS) {
            throw new IllegalArgumentException("Invalid column.");
        }

        if (board[0][column] != 0) {
            throw new IllegalArgumentException("This column is full.");
        }

        int row = ROWS - 1;

        while (board[row][column] != 0) {
            row--;
        }

        board[row][column] = currentPlayer;
        moveCount++;

        if (hasFour(row, column)) {
            winner = currentPlayer;
        } else if (!isDraw()) {
            currentPlayer = 3 - currentPlayer;
        }

        return row;
    }

    private boolean hasFour(int row, int column) {
        int[][] directions = {
            {0, 1},   // Horizontal
            {1, 0},   // Vertical
            {1, 1},   // Diagonal
            {1, -1}   // Other diagonal
        };

        for (int[] direction : directions) {
            int dr = direction[0];
            int dc = direction[1];

            int count = 1
                + countDiscs(row, column, dr, dc)
                + countDiscs(row, column, -dr, -dc);

            if (count >= 4) {
                return true;
            }
        }

        return false;
    }

    private int countDiscs(int row, int column, int dr, int dc) {
        int count = 0;
        row += dr;
        column += dc;

        while (row >= 0 && row < ROWS
                && column >= 0 && column < COLUMNS
                && board[row][column] == currentPlayer) {
            count++;
            row += dr;
            column += dc;
        }

        return count;
    }
}