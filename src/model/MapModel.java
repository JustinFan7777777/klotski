package model;

public class MapModel {
    int[][] matrix;
    private final int[][] initialMatrix;

    public void reset() {
        this.matrix = deepCopy(initialMatrix);
    }

    public int[][] deepCopy(int[][] src) {
        int[][] copy = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            copy[i] = src[i].clone();
        }
        return copy;
    }

    public MapModel(int[][] matrix) {
        this.matrix = deepCopy(matrix);
        this.initialMatrix = deepCopy(matrix);
    }

    public int getWidth() {
        return this.matrix[0].length;
    }

    public int getHeight() {
        return this.matrix.length;
    }

    public int getId(int row, int col) {
        return matrix[row][col];
    }

    public int[][] getMatrix() {
        return matrix;
    }

    public boolean checkInWidthSize(int col) {
        return col >= 0 && col < matrix[0].length;
    }

    public boolean checkInHeightSize(int row) {
        return row >= 0 && row < matrix.length;
    }

    public void updateMatrix(int[][] newMatrix) {
        this.matrix = newMatrix;
    }

    public void setMatrix(int[][] matrix) {
        this.matrix = matrix;
    }
}
