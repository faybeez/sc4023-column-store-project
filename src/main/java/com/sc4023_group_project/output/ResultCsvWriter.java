package com.sc4023_group_project.output;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import com.sc4023_group_project.query.ScanResult;
import com.sc4023_group_project.storage.ColumnStore;
import com.sc4023_group_project.storage.IColumnStore;
import com.sc4023_group_project.storage.ImprovedColumnStore;

public final class ResultCsvWriter {
    private ResultCsvWriter() {
    }

    public static void write(Path outputPath, List<ScanResult> results, IColumnStore store) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            if(results == null || results.isEmpty()) {
                System.out.println("No results found.");
                return;
            }

            writer.write("x,y,Year,Month,Town,Block,Floor_Area,Flat_Model,Lease_Commence_Date,Price_Per_Square_Meter");
            writer.newLine();

            if (store instanceof ImprovedColumnStore) {
                ImprovedColumnStore s = (ImprovedColumnStore) store;
                for (ScanResult result : results) {
                    if (!result.isFound()) {
                        writer.write(result.getX() + "," + result.getY() + ",No result");
                        writer.newLine();
                        continue;
                    }

                    int row = result.getRowIndex();
                    int[] yearMonth = s.getYearMonth(row);

                    writer.write(
                            result.getX() + "," +
                                    result.getY() + "," +
                                    yearMonth[0] + "," +
                                    yearMonth[1] + "," +
                                    escapeCsv(s.getTownNameByCode(s.town[row])) + "," +
                                    escapeCsv(s.getBlockNameByCode(s.block[row])) + "," +
                                    formatDouble(s.floorAreaSqm[row]) + "," +
                                    escapeCsv(s.reverseFlatModelMapping.get(s.flatModel[row])) + "," +
                                    s.leaseCommenceDate[row] + "," +
                                    formatDouble(result.getMinPricePerSqm()));
                    writer.newLine();
                }
            } else if (store instanceof ColumnStore) {
                ColumnStore s = (ColumnStore) store;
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
                                    s.year[row] + "," +
                                    s.month[row] + "," +
                                    escapeCsv(s.town[row]) + "," +
                                    escapeCsv(s.block[row]) + "," +
                                    formatDouble(s.floorAreaSqm[row]) + "," +
                                    escapeCsv(s.flatModel[row]) + "," +
                                    s.leaseCommenceDate[row] + "," +
                                    formatDouble(result.getMinPricePerSqm()));
                    writer.newLine();
                }
            } else {
                throw new IllegalArgumentException("Unsupported store type: " + store.getClass().getName());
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