package com.sc4023_group_project;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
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

    private static final class RunReport {
        public final String csvName;
        public final double computeMs;
        public final double writeMs;
        public final int validPairCount;

        public RunReport(String csvName, double computeMs, double writeMs, int validPairCount) {
            this.validPairCount = validPairCount;
            this.csvName = csvName;
            this.computeMs = computeMs;
            this.writeMs = writeMs;
        }
    }

    private enum StoreType { NORMAL, IMPROVED }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

        Path csvPath = Paths.get("data", "ResalePricesSingapore.csv");

        StoreType storeType = askStoreType(in);

        // building the store
        Object storeObj = null;
        long buildStart = System.nanoTime();
        if (storeType == StoreType.NORMAL) {
            storeObj = ColumnStore.load(csvPath);
        } else {
            storeObj = ImprovedColumnStore.load(csvPath);
        }
        long buildEnd = System.nanoTime();

        int recordCount = (storeType == StoreType.NORMAL)
                ? ((ColumnStore) storeObj).size()
                : ((ImprovedColumnStore) storeObj).size();

        System.out.println();
        System.out.println("Store built successfully: " + storeType);
        System.out.printf("Build time: %.3f ms%n", (buildEnd - buildStart) / 1_000_000.0);
        System.out.println("Total records: " + recordCount);
        System.out.println();

        // matric number 
        String matricNumber = askMatric(in);
        QueryConfig config = MatricQueryParser.parse(matricNumber);
        System.out.println(config);

        while (true) {
            System.out.println();
            System.out.println("===== MENU =====");
            System.out.println("1) Change matric number");
            System.out.println("2) Run");
            System.out.println("3) Exit");
            int choice = askIntInRange(in, "Select option (1-3): ", 1, 3);

            if (choice == 1) {
                matricNumber = askMatric(in);
                config = MatricQueryParser.parse(matricNumber);
                System.out.println(config);
                continue;
            }

            if (choice == 3) {
                System.out.println("Bye!");
                return;
            }

            // choice 2
            RunReport report = runFlow(in, storeType, storeObj, config);

            if (report == null) {
                continue;
            }

            // print compute/write times
            System.out.println();
            System.out.println("===== RUN RESULT =====");
            System.out.println("Valid (x, y) pairs: " + report.validPairCount);
            System.out.println("CSV: " + report.csvName);
            System.out.printf("Compute time: %.3f ms%n", report.computeMs);
            System.out.printf("Write time:   %.3f ms%n", report.writeMs);
        }
    }

    private static RunReport runFlow(BufferedReader in, StoreType storeType, Object storeObj, QueryConfig config) throws IOException {
        System.out.println();
        System.out.println("===== RUN MODE =====");

        if (storeType == StoreType.NORMAL) {
            System.out.println("1) baseline");
            System.out.println("2) optimized");
            //System.out.println("3) validate (single x,y)");
            System.out.println("4) back");
            int mode = askIntInRange(in, "Select mode (1-4): ", 1, 4);

            ColumnStore store = (ColumnStore) storeObj;

            return switch (mode) {
                case 1 -> runBaseline(store, config);
                case 2 -> runOptimized(store, config);
                // case 3 -> {
                //     int x = askIntInRange(in, "Enter x (1-8): ", 1, 8);
                //     int y = askIntInRange(in, "Enter y (80-150): ", 80, 150);
                //     yield runValidationWithReport(store, config, x, y);
                // }
                default -> null; // back
            };

        } else {
            System.out.println("1) baseline-imp");
            System.out.println("2) optimized-imp");
            System.out.println("3) back");
            int mode = askIntInRange(in, "Select mode (1-3): ", 1, 3);

            ImprovedColumnStore store = (ImprovedColumnStore) storeObj;

            return switch (mode) {
                case 1 -> runBaselineImp(store, config);
                case 2 -> runOptimizedImp(store, config);
                default -> null;
            };
        }
    }

    private static StoreType askStoreType(BufferedReader in) throws IOException {
        System.out.println("===== STORE TYPE =====");
        System.out.println("1) Normal ColumnStore");
        System.out.println("2) ImprovedColumnStore");
        int choice = askIntInRange(in, "Choose store type (1-2): ", 1, 2);
        return (choice == 1) ? StoreType.NORMAL : StoreType.IMPROVED;
    }

    private static String askMatric(BufferedReader in) throws IOException {
        while (true) {
            System.out.print("Enter matric number (e.g., A5656567B): ");
            String s = in.readLine();
            if (s == null) return ""; // EOF
            s = s.trim();
            if (!s.isEmpty()) return s;
            System.out.println("Matric number cannot be empty.");
        }
    }

    private static int askIntInRange(BufferedReader in, String prompt, int min, int max) throws IOException {
        while (true) {
            System.out.print(prompt);
            String line = in.readLine();
            if (line == null) return min;
            line = line.trim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }


    private static RunReport runBaselineImp(ImprovedColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesBaselineImp(store, config);
        long scanEndTime = System.nanoTime();
        long writeStartTime = System.nanoTime();
        Path outputPath = buildOutputPath(config, "baseline", StoreType.IMPROVED);
        long writeEndTime = System.nanoTime();

        return new RunReport(outputPath.toString(), (scanEndTime - scanStartTime) / 1_000_000.0, (writeEndTime - writeStartTime) / 1_000_000.0, validResults.size());
    }

    private static RunReport runOptimizedImp(ImprovedColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesOptimizedImp(store, config);
        long scanEndTime = System.nanoTime();
        long writeStartTime = System.nanoTime();
        Path outputPath = buildOutputPath(config, "optimized", StoreType.IMPROVED);
        ResultCsvWriter.writeImproved(outputPath, validResults, store);
        long writeEndTime = System.nanoTime();

        return new RunReport(outputPath.toString(), (scanEndTime - scanStartTime) / 1_000_000.0, (writeEndTime - writeStartTime) / 1_000_000.0, validResults.size());
    }

    private static RunReport runBaseline(ColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesBaseline(store, config);
        long scanEndTime = System.nanoTime();
        long writeStartTime = System.nanoTime();
        Path outputPath = buildOutputPath(config, "baseline", StoreType.NORMAL);
        ResultCsvWriter.write(outputPath, validResults, store);
        long writeEndTime = System.nanoTime();
        
        return new RunReport(outputPath.toString(), (scanEndTime - scanStartTime) / 1_000_000.0, (writeEndTime - writeStartTime) / 1_000_000.0, validResults.size());
    }

    private static RunReport runOptimized(ColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesOptimized(store, config);
        long scanEndTime = System.nanoTime();
        long writeStartTime = System.nanoTime();
        Path outputPath = buildOutputPath(config, "optimized", StoreType.NORMAL);
        ResultCsvWriter.write(outputPath, validResults, store);
        long writeEndTime = System.nanoTime();

        return new RunReport(outputPath.toString(), (scanEndTime - scanStartTime) / 1_000_000.0, (writeEndTime - writeStartTime) / 1_000_000.0, validResults.size());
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
        System.out
                .println("[VALIDATION] Threshold Pass: " + result.passesThreshold(ScanEngine.PRICE_PER_SQM_THRESHOLD));
    }
    private static Path buildOutputPath(QueryConfig config, String mode, StoreType storeType) {
        String storeSuffix = (storeType == StoreType.NORMAL) ? "normal" : "improved";
        return Paths.get("ScanResult_" + config.getMatricNumber() + "_" + mode + "_" + storeSuffix + ".csv");
    }
}