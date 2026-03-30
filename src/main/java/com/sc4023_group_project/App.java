package com.sc4023_group_project;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.sc4023_group_project.output.ResultCsvWriter;
import com.sc4023_group_project.query.MatricQueryParser;
import com.sc4023_group_project.query.QueryConfig;
import com.sc4023_group_project.query.ScanEngine;
import com.sc4023_group_project.query.ScanResult;
import com.sc4023_group_project.storage.ColumnStore;
import com.sc4023_group_project.storage.ImprovedColumnStore;

public class App {
    public static void main(String[] args) throws IOException {
        Path csvPath = Paths.get("data", "ResalePricesSingapore.csv");
        ColumnStore store = ColumnStore.load(csvPath);

        System.out.println("ColumnStore created successfully.");
        System.out.println("Total records: " + store.size());

        if (args.length == 0) {
            System.out.println("No matric number provided.");
            System.out.println("Example baseline run:");
            System.out.println("mvn exec:java \"-Dexec.args=A5656567B baseline\"");
            System.out.println("Example optimized run:");
            System.out.println("mvn exec:java \"-Dexec.args=A5656567B optimized\"");
            System.out.println("Example validation run:");
            System.out.println("mvn exec:java \"-Dexec.args=A5656567B validate 3 85\"");
            return;
        }

        String matricNumber = args[0];
        String mode = args.length >= 2 ? args[1].toLowerCase() : "optimized";

        QueryConfig config = MatricQueryParser.parse(matricNumber);
        System.out.println(config);

        switch (mode) {
            case "baseline" -> runBaseline(store, config);
            case "optimized" -> runOptimized(store, config);
            case "validate" -> runValidation(store, config, args);
            case "baseline-imp" -> {
                ImprovedColumnStore improvedStore = ImprovedColumnStore.load(csvPath);
                runBaselineImp(improvedStore, config);
            }
            default -> {
                System.out.println("Unknown mode: " + mode);
                System.out.println("Supported modes: baseline, optimized, validate");
            }
        }
    }

    private static void runBaselineImp(ImprovedColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesBaselineImp(store, config);
        long scanEndTime = System.nanoTime();

        System.out.println("[BASELINE] Number of valid (x, y) pairs: " + validResults.size());
        System.out.printf("[BASELINE] Scan time: %.3f ms%n", (scanEndTime - scanStartTime) / 1_000_000.0);

        long writeStartTime = System.nanoTime();
        Path outputPath = Paths.get("ScanResult_" + config.getMatricNumber() + "_baseline.csv");
        ResultCsvWriter.writeImproved(outputPath, validResults, store);
        long writeEndTime = System.nanoTime();

        System.out.printf("[BASELINE] CSV write time: %.3f ms%n", (writeEndTime - writeStartTime) / 1_000_000.0);
        System.out.println("[BASELINE] Output CSV written to: " + outputPath.toAbsolutePath());
    }

    private static void runBaseline(ColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesBaseline(store, config);
        long scanEndTime = System.nanoTime();

        System.out.println("[BASELINE] Number of valid (x, y) pairs: " + validResults.size());
        System.out.printf("[BASELINE] Scan time: %.3f ms%n", (scanEndTime - scanStartTime) / 1_000_000.0);

        long writeStartTime = System.nanoTime();
        Path outputPath = Paths.get("ScanResult_" + config.getMatricNumber() + "_baseline.csv");
        ResultCsvWriter.write(outputPath, validResults, store);
        long writeEndTime = System.nanoTime();

        System.out.printf("[BASELINE] CSV write time: %.3f ms%n", (writeEndTime - writeStartTime) / 1_000_000.0);
        System.out.println("[BASELINE] Output CSV written to: " + outputPath.toAbsolutePath());
    }

    private static void runOptimized(ColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesOptimized(store, config);
        long scanEndTime = System.nanoTime();

        System.out.println("[OPTIMIZED] Number of valid (x, y) pairs: " + validResults.size());
        System.out.printf("[OPTIMIZED] Scan time: %.3f ms%n", (scanEndTime - scanStartTime) / 1_000_000.0);

        long writeStartTime = System.nanoTime();
        Path outputPath = Paths.get("ScanResult_" + config.getMatricNumber() + "_optimized.csv");
        ResultCsvWriter.write(outputPath, validResults, store);
        long writeEndTime = System.nanoTime();

        System.out.printf("[OPTIMIZED] CSV write time: %.3f ms%n", (writeEndTime - writeStartTime) / 1_000_000.0);
        System.out.println("[OPTIMIZED] Output CSV written to: " + outputPath.toAbsolutePath());

        // --- Previous preview / validation block kept for reference ---
        // int previewCount = Math.min(10, validResults.size());
        // for (int i = 0; i < previewCount; i++) {
        //     ScanResult result = validResults.get(i);
        //     int row = result.getRowIndex();
        //
        //     System.out.println("--------------------------------------------------");
        //     System.out.println(result);
        //     System.out.println("Year: " + store.year[row]);
        //     System.out.println("Month: " + store.month[row]);
        //     System.out.println("Town: " + store.town[row]);
        //     System.out.println("Block: " + store.block[row]);
        //     System.out.println("Floor Area: " + store.floorAreaSqm[row]);
        //     System.out.println("Flat Model: " + store.flatModel[row]);
        //     System.out.println("Lease Commence Date: " + store.leaseCommenceDate[row]);
        //     System.out.println("Resale Price: " + store.resalePrice[row]);
        //     System.out.println("Price Per Sqm: " + result.getMinPricePerSqm());
        // }
    }

    private static void runValidation(ColumnStore store, QueryConfig config, String[] args) {
        if (args.length < 4) {
            System.out.println("Validation mode requires x and y.");
            System.out.println("Example:");
            System.out.println("mvn exec:java \"-Dexec.args=A5656567B validate 3 85\"");
            return;
        }

        int x = Integer.parseInt(args[2]);
        int y = Integer.parseInt(args[3]);

        ScanResult result = ScanEngine.scanSingleQuery(store, config, x, y);

        System.out.println("[VALIDATION] Query pair: x=" + x + ", y=" + y);
        System.out.println("[VALIDATION] Start month: " + config.getStartMonth());
        System.out.println("[VALIDATION] Target year: " + config.getTargetYear());
        System.out.println("[VALIDATION] Allowed towns: " + String.join(", ", config.getAllowedTownNames()));

        if (!result.isFound()) {
            System.out.println("[VALIDATION] No result found.");
            return;
        }

        int row = result.getRowIndex();

        System.out.println("[VALIDATION] Matched row index: " + row);
        System.out.println("[VALIDATION] Year: " + store.year[row]);
        System.out.println("[VALIDATION] Month: " + store.month[row]);
        System.out.println("[VALIDATION] Town: " + store.town[row]);
        System.out.println("[VALIDATION] Block: " + store.block[row]);
        System.out.println("[VALIDATION] Floor Area: " + store.floorAreaSqm[row]);
        System.out.println("[VALIDATION] Flat Model: " + store.flatModel[row]);
        System.out.println("[VALIDATION] Lease Commence Date: " + store.leaseCommenceDate[row]);
        System.out.println("[VALIDATION] Resale Price: " + store.resalePrice[row]);
        System.out.println("[VALIDATION] Price Per Sqm: " + result.getMinPricePerSqm());
        System.out.println("[VALIDATION] Threshold Pass: " + result.passesThreshold(ScanEngine.PRICE_PER_SQM_THRESHOLD));
    }
}