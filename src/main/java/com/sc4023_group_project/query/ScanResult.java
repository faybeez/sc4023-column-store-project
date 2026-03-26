package com.sc4023_group_project.query;

public class ScanResult {
    private final int x;
    private final int y;
    private final boolean found;
    private final int rowIndex;
    private final double minPricePerSqm;

    public ScanResult(int x, int y, boolean found, int rowIndex, double minPricePerSqm) {
        this.x = x;
        this.y = y;
        this.found = found;
        this.rowIndex = rowIndex;
        this.minPricePerSqm = minPricePerSqm;
    }

    public static ScanResult noResult(int x, int y) {
        return new ScanResult(x, y, false, -1, Double.NaN);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isFound() {
        return found;
    }

    public int getRowIndex() {
        return rowIndex;
    }

    public double getMinPricePerSqm() {
        return minPricePerSqm;
    }

    public boolean passesThreshold(double threshold) {
        return found && minPricePerSqm <= threshold;
    }

    @Override
    public String toString() {
        if (!found) {
            return "ScanResult{x=" + x + ", y=" + y + ", result=No result}";
        }

        return "ScanResult{" +
                "x=" + x +
                ", y=" + y +
                ", rowIndex=" + rowIndex +
                ", minPricePerSqm=" + minPricePerSqm +
                '}';
    }
}