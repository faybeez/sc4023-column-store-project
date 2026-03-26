package com.sc4023_group_project.query;

import java.util.ArrayList;
import java.util.List;

import com.sc4023_group_project.storage.ColumnStore;

public final class ScanEngine {
    public static final double PRICE_PER_SQM_THRESHOLD = 4725.0;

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

    public static List<ScanResult> scanAllValidQueries(ColumnStore store, QueryConfig config) {
        List<ScanResult> validResults = new ArrayList<>();

        for (int x = 1; x <= 8; x++) {
            for (int y = 80; y <= 150; y++) {
                ScanResult result = scanSingleQuery(store, config, x, y);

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
        if (x < 1 || x > 8) {
            throw new IllegalArgumentException("x must be between 1 and 8");
        }

        if (y < 80 || y > 150) {
            throw new IllegalArgumentException("y must be between 80 and 150");
        }
    }
}