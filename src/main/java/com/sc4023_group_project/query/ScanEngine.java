package com.sc4023_group_project.query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.sc4023_group_project.storage.ColumnStore;
import com.sc4023_group_project.storage.ImprovedColumnStore;

public final class ScanEngine {
    public static final double PRICE_PER_SQM_THRESHOLD = 4725.0;
    private static final int MIN_X = 1;
    private static final int MAX_X = 8;
    private static final int MIN_Y = 80;
    private static final int MAX_Y = 150;

    private ScanEngine() {
    }

    public static ScanResult scanSingleQuery(ColumnStore store, QueryConfig config, int x, int y) {
        validateInputs(x, y);

        int startCode = config.getStartYearMonthCode();
        int endCode = startCode + (x - 1);

        int bestRowIndex = -1;
        double bestPricePerSqm = Double.POSITIVE_INFINITY;

        for (int i = 0; i < store.size(); i++) {
            if (!matchesTimeWindow(store.yearMonthCode[i], startCode, endCode)) {
                continue;
            }

            if (!config.isTownAllowed(store.townCode[i])) {
                continue;
            }

            if (store.floorAreaSqm[i] < y) {
                continue;
            }

            double pricePerSqm = store.resalePrice[i] / store.floorAreaSqm[i];

            if (pricePerSqm < bestPricePerSqm) {
                bestPricePerSqm = pricePerSqm;
                bestRowIndex = i;
            }
        }

        if (bestRowIndex == -1) {
            return ScanResult.noResult(x, y);
        }

        return new ScanResult(x, y, true, bestRowIndex, bestPricePerSqm);
    }

    public static ScanResult scanSingleQueryImp(ImprovedColumnStore store, QueryConfig config, int x, int y) {
        validateInputs(x, y);

        int startCode = config.getStartYearMonthCode();
        int endCode = startCode + (x - 1);

        int bestRowIndex = -1;
        double bestPricePerSqm = Double.POSITIVE_INFINITY;

        int firstIdx = lowerBoundYearMonthCode(store, startCode);
        int endExclusive = upperBoundYearMonthCode(store, endCode);

        for (int i = firstIdx; i < endExclusive; i++) {
            if (!matchesTimeWindow(store.yearMonthCode[i], startCode, endCode)) {
                continue;
            }

            if (!config.isTownAllowed(store.town[i])) {
                continue;
            }

            if (store.floorAreaSqm[i] < y) {
                continue;
            }

            double pricePerSqm = store.resalePrice[i] / store.floorAreaSqm[i];

            if (pricePerSqm < bestPricePerSqm) {
                bestPricePerSqm = pricePerSqm;
                bestRowIndex = i;
            }
        }

        if (bestRowIndex == -1) {
            return ScanResult.noResult(x, y);
        }

        return new ScanResult(x, y, true, bestRowIndex, bestPricePerSqm);
    }

    public static List<ScanResult> scanAllValidQueriesBaselineImp(ImprovedColumnStore store, QueryConfig config) {
        List<ScanResult> validResults = new ArrayList<>();

        for (int x = MIN_X; x <= MAX_X; x++) {
            for (int y = MIN_Y; y <= MAX_Y; y++) {
                ScanResult result = scanSingleQueryImp(store, config, x, y);

                if (result.passesThreshold(PRICE_PER_SQM_THRESHOLD)) {
                    validResults.add(result);
                }
            }
        }

        return validResults;
    }


    public static List<ScanResult> scanAllValidQueriesBaseline(ColumnStore store, QueryConfig config) {
        List<ScanResult> validResults = new ArrayList<>();

        for (int x = MIN_X; x <= MAX_X; x++) {
            for (int y = MIN_Y; y <= MAX_Y; y++) {
                ScanResult result = scanSingleQuery(store, config, x, y);

                if (result.passesThreshold(PRICE_PER_SQM_THRESHOLD)) {
                    validResults.add(result);
                }
            }
        }

        return validResults;
    }

    /**
     * Optimized scanning for ImprovedColumnStore using binary search on sorted yearMonthCode.
     * Leverages pre-sorted data to efficiently find matching time windows.
     * Single-pass per x-value batches results for all y-values.
     */
    public static List<ScanResult> scanAllValidQueriesOptimizedImp(ImprovedColumnStore store, QueryConfig config) {
        List<ScanResult> validResults = new ArrayList<>();

        int startCode = config.getStartYearMonthCode();

        for (int x = MIN_X; x <= MAX_X; x++) {
            int endCode = startCode + (x - 1);

            // Binary search to find range of rows matching time window
            int firstIdx = lowerBoundYearMonthCode(store, startCode);
            int endExclusive = upperBoundYearMonthCode(store, endCode);

            int[] bestRowByY = new int[MAX_Y + 1];
            double[] bestPriceByY = new double[MAX_Y + 1];

            Arrays.fill(bestRowByY, -1);
            Arrays.fill(bestPriceByY, Double.POSITIVE_INFINITY);

            // Only scan rows in matching time window
           for (int row = firstIdx; row < endExclusive; row++) {
                if (!config.isTownAllowed(store.town[row])) {
                    continue;
                }

                double floorArea = store.floorAreaSqm[row];
                int maxEligibleY = Math.min(MAX_Y, (int) Math.floor(floorArea));

                if (maxEligibleY < MIN_Y) {
                    continue;
                }

                double pricePerSqm = store.resalePrice[row] / floorArea;

                for (int y = MIN_Y; y <= maxEligibleY; y++) {
                    if (pricePerSqm < bestPriceByY[y]) {
                        bestPriceByY[y] = pricePerSqm;
                        bestRowByY[y] = row;
                    }
                }
            }

            for (int y = MIN_Y; y <= MAX_Y; y++) {
                if (bestRowByY[y] == -1) {
                    continue;
                }

                ScanResult result = new ScanResult(x, y, true, bestRowByY[y], bestPriceByY[y]);

                if (result.passesThreshold(PRICE_PER_SQM_THRESHOLD)) {
                    validResults.add(result);
                }
            }
        }

        return validResults;
    }

    public static List<ScanResult> scanAllValidQueriesOptimized(ColumnStore store, QueryConfig config) {
        List<ScanResult> validResults = new ArrayList<>();

        int startCode = config.getStartYearMonthCode();

        for (int x = MIN_X; x <= MAX_X; x++) {
            int endCode = startCode + (x - 1);

            int[] bestRowByY = new int[MAX_Y + 1];
            double[] bestPriceByY = new double[MAX_Y + 1];

            Arrays.fill(bestRowByY, -1);
            Arrays.fill(bestPriceByY, Double.POSITIVE_INFINITY);

            for (int row = 0; row < store.size(); row++) {
                if (!matchesTimeWindow(store.yearMonthCode[row], startCode, endCode)) {
                    continue;
                }

                if (!config.isTownAllowed(store.townCode[row])) {
                    continue;
                }

                double floorArea = store.floorAreaSqm[row];
                int maxEligibleY = Math.min(MAX_Y, (int) Math.floor(floorArea));

                if (maxEligibleY < MIN_Y) {
                    continue;
                }

                double pricePerSqm = store.resalePrice[row] / floorArea;

                for (int y = MIN_Y; y <= maxEligibleY; y++) {
                    if (pricePerSqm < bestPriceByY[y]) {
                        bestPriceByY[y] = pricePerSqm;
                        bestRowByY[y] = row;
                    }
                }
            }

            for (int y = MIN_Y; y <= MAX_Y; y++) {
                if (bestRowByY[y] == -1) {
                    continue;
                }

                ScanResult result = new ScanResult(x, y, true, bestRowByY[y], bestPriceByY[y]);

                if (result.passesThreshold(PRICE_PER_SQM_THRESHOLD)) {
                    validResults.add(result);
                }
            }
        }

        return validResults;
    }

    private static boolean matchesTimeWindow(int yearMonthCode, int startCode, int endCode) {
        return yearMonthCode >= startCode && yearMonthCode <= endCode;
    }

    private static void validateInputs(int x, int y) {
        if (x < MIN_X || x > MAX_X) {
            throw new IllegalArgumentException("x must be between 1 and 8");
        }

        if (y < MIN_Y || y > MAX_Y) {
            throw new IllegalArgumentException("y must be between 80 and 150");
        }
    }
    private static int lowerBoundYearMonthCode(ImprovedColumnStore store, int target) {
        int lo = 0;
        int hi = store.size();

        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;

            if (store.yearMonthCode[mid] < target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }

        return lo; // first index with value >= target
    }

    private static int upperBoundYearMonthCode(ImprovedColumnStore store, int target) {
        int lo = 0;
        int hi = store.size();

        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;

            if (store.yearMonthCode[mid] <= target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }

        return lo; // first index with value > target
    }
}