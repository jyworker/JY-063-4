package code.replay;

import java.util.Arrays;

public class GameState {
    private int stepNumber;
    private int[][] board;
    private boolean blackTurn;
    private int whiteEat;
    private int blackEat;
    private int fromRow;
    private int fromCol;
    private int toRow;
    private int toCol;
    private long timestamp;

    public GameState() {
    }

    public GameState(int stepNumber, int[][] board, boolean blackTurn, int whiteEat, int blackEat,
                     int fromRow, int fromCol, int toRow, int toCol) {
        this.stepNumber = stepNumber;
        this.board = deepCopyBoard(board);
        this.blackTurn = blackTurn;
        this.whiteEat = whiteEat;
        this.blackEat = blackEat;
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.timestamp = System.currentTimeMillis();
    }

    public static int[][] deepCopyBoard(int[][] original) {
        if (original == null) {
            return null;
        }
        int[][] copy = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return copy;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public int[][] getBoard() {
        return board;
    }

    public void setBoard(int[][] board) {
        this.board = board;
    }

    public boolean isBlackTurn() {
        return blackTurn;
    }

    public void setBlackTurn(boolean blackTurn) {
        this.blackTurn = blackTurn;
    }

    public int getWhiteEat() {
        return whiteEat;
    }

    public void setWhiteEat(int whiteEat) {
        this.whiteEat = whiteEat;
    }

    public int getBlackEat() {
        return blackEat;
    }

    public void setBlackEat(int blackEat) {
        this.blackEat = blackEat;
    }

    public int getFromRow() {
        return fromRow;
    }

    public void setFromRow(int fromRow) {
        this.fromRow = fromRow;
    }

    public int getFromCol() {
        return fromCol;
    }

    public void setFromCol(int fromCol) {
        this.fromCol = fromCol;
    }

    public int getToRow() {
        return toRow;
    }

    public void setToRow(int toRow) {
        this.toRow = toRow;
    }

    public int getToCol() {
        return toCol;
    }

    public void setToCol(int toCol) {
        this.toCol = toCol;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "GameState{step=" + stepNumber + ", blackTurn=" + blackTurn +
               ", whiteEat=" + whiteEat + ", blackEat=" + blackEat +
               ", move=(" + fromRow + "," + fromCol + ")->(" + toRow + "," + toCol + ")}";
    }
}
