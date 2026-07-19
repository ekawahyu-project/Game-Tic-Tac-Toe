public class GameLogic {

    public static final char EMPTY = '-';
    public static final char PLAYER_X = 'X';
    public static final char PLAYER_O = 'O';

    private final char[][] board = new char[3][3];
    private char currentPlayer = PLAYER_X;
    private boolean gameOver = false;
    private int[][] winLine = null; // {{row,col}, {row,col}, {row,col}}

    public GameLogic() {
        reset();
    }

    public void reset() {
        for (char[] row : board) java.util.Arrays.fill(row, EMPTY);
        currentPlayer = PLAYER_X;
        gameOver = false;
        winLine = null;
    }

    public boolean play(int row, int col) {
        if (gameOver || board[row][col] != EMPTY) return false;

        board[row][col] = currentPlayer;
        winLine = findWinLine(currentPlayer);

        if (winLine != null) {
            gameOver = true;
        } else if (isFull()) {
            gameOver = true;
        } else {
            currentPlayer = (currentPlayer == PLAYER_X) ? PLAYER_O : PLAYER_X;
        }
        return true;
    }

    private boolean isFull() {
        for (char[] row : board)
            for (char c : row)
                if (c == EMPTY) return false;
        return true;
    }

    private int[][] findWinLine(char p) {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == p && board[i][1] == p && board[i][2] == p)
                return new int[][]{{i, 0}, {i, 1}, {i, 2}};
            if (board[0][i] == p && board[1][i] == p && board[2][i] == p)
                return new int[][]{{0, i}, {1, i}, {2, i}};
        }
        if (board[0][0] == p && board[1][1] == p && board[2][2] == p)
            return new int[][]{{0, 0}, {1, 1}, {2, 2}};
        if (board[0][2] == p && board[1][1] == p && board[2][0] == p)
            return new int[][]{{0, 2}, {1, 1}, {2, 0}};
        return null;
    }

    public char cellAt(int row, int col) { return board[row][col]; }
    public char getCurrentPlayer() { return currentPlayer; }
    public boolean isGameOver() { return gameOver; }
    public boolean isDraw() { return gameOver && winLine == null; }
    public char getWinner() { return (winLine != null) ? currentPlayer : EMPTY; }
    public int[][] getWinLine() { return winLine; }
}