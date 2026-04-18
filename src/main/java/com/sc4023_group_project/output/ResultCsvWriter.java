package com.sc4023_group_project.output;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import com.sc4023_group_project.query.ScanResult;
import com.sc4023_group_project.storage.ColumnStore;
import com.sc4023_group_project.storage.ImprovedColumnStore;

public final class ResultCsvWriter {
    private ResultCsvWriter() {
    }

    public static void write(Path outputPath, List<ScanResult> results, ColumnStore store) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            writer.write("x,y,Year,Month,Town,Block,Floor_Area,Flat_Model,Lease_Commence_Date,Price_Per_Square_Meter");
            writer.newLine();

            for (ScanResult result : results) {
                if (!result.isFound()) {
                    writer.write(result.getX() + "," + result.getY() + ",No result");
                    writer.newLine();
                    continue;
                }

                int row = result.getRowIndex();

                writer.write(
                        result.getX() + "," +
                        result.getY() + "," +
                        store.year[row] + "," +
                        store.month[row] + "," +
                        escapeCsv(store.town[row]) + "," +
                        escapeCsv(store.block[row]) + "," +
                        formatDouble(store.floorAreaSqm[row]) + "," +
                        escapeCsv(store.flatModel[row]) + "," +
                        store.leaseCommenceDate[row] + "," +
                        formatDouble(result.getMinPricePerSqm())
                );
                writer.newLine();
            }
        }
    }

    public static void writeImproved(Path outputPath, List<ScanResult> results, ImprovedColumnStore store) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            writer.write("x,y,Year,Month,Town,Block,Floor_Area,Flat_Model,Lease_Commence_Date,Price_Per_Square_Meter");
            writer.newLine();

            for (ScanResult result : results) {
                if (!result.isFound()) {
                    writer.write(result.getX() + "," + result.getY() + ",No result");
                    writer.newLine();
                    continue;
                }

                int row = result.getRowIndex();
                int[] yearMonth = store.getYearMonth(row);

                writer.write(
                        result.getX() + "," +
                        result.getY() + "," +
                        yearMonth[0] + "," +
                        yearMonth[1] + "," +
                        escapeCsv(store.getTownNameByCode(store.town[row])) + "," +
                        escapeCsv(store.getBlockNameByCode(store.block[row])) + "," +
                        formatDouble(store.floorAreaSqm[row]) + "," +
                        escapeCsv(store.reverseFlatModelMapping.get(store.flatModel[row])) + "," +
                        store.leaseCommenceDate[row] + "," +
                        formatDouble(result.getMinPricePerSqm())
                );
                writer.newLine();
            }
        }
    }

    private static String formatDouble(double value) {
        return String.format(Locale.US, "%.6f", value);
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");

        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}