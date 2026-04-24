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
import com.sc4023_group_project.storage.IColumnStore;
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

    private enum StoreType {
        NORMAL, IMPROVED
    }

    private static final Path storePath = Paths.get("data", "saved_stores");
    private static final String csvFileName = "ResalePricesSingapore";

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

        Path csvPath = Paths.get("data", csvFileName + ".csv");

        StoreType storeType = askStoreType(in);

        // ask if want to load
        IColumnStore storeObj = askAndLoadStore(in, storeType);
        boolean loadedFromStore = (storeObj != null);

        // if not loaded, build
        if (!loadedFromStore) {
            long buildStart = System.nanoTime();
            if (storeType == StoreType.NORMAL) {
                storeObj = ColumnStore.load(csvPath);
            } else {
                storeObj = ImprovedColumnStore.load(csvPath);
            }
            long buildEnd = System.nanoTime();

            System.out.println();
            System.out.println("Store built successfully: " + storeType);
            System.out.printf("Build time: %.3f ms%n", (buildEnd - buildStart) / 1_000_000.0);
            System.out.println("Total records: " + storeObj.size());
            System.out.println();

            // ask if want to save
            askAndSaveStore(in, storeObj);
        }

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

    private static RunReport runFlow(BufferedReader in, StoreType storeType, IColumnStore storeObj, QueryConfig config)
            throws IOException {
        System.out.println();
        System.out.println("===== RUN MODE =====");

        System.out.println("1) baseline");
        System.out.println("2) optimized");
        System.out.println("3) back");
        int mode = askIntInRange(in, "Select mode (1-3): ", 1, 3);

        return switch (mode) {
            case 1 -> runBaseline(storeObj, config);
            case 2 -> runOptimized(storeObj, config);
            default -> null;
        };
    }

    private static StoreType askStoreType(BufferedReader in) throws IOException {
        System.out.println("===== STORE TYPE =====");
        System.out.println("1) Normal Column Store");
        System.out.println("2) Improved Column Store");
        int choice = askIntInRange(in, "Choose store type (1-2): ", 1, 2);
        return (choice == 1) ? StoreType.NORMAL : StoreType.IMPROVED;
    }

    private static String askMatric(BufferedReader in) throws IOException {
        while (true) {
            System.out.print("Enter matric number (e.g., A5656567B): ");
            String s = in.readLine();
            if (s == null)
                return ""; // EOF
            s = s.trim();
            if (!s.isEmpty())
                return s;
            System.out.println("Matric number cannot be empty.");
        }
    }

    private static int askIntInRange(BufferedReader in, String prompt, int min, int max) throws IOException {
        while (true) {
            System.out.print(prompt);
            String line = in.readLine();
            if (line == null)
                return min;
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

    private static RunReport runBaseline(IColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesBaseline(store, config);
        long scanEndTime = System.nanoTime();

        if (validResults.isEmpty()) {
            System.out.println("No valid (x, y) pairs found. Skipping CSV write.");
            return new RunReport("N/A", (scanEndTime - scanStartTime) / 1_000_000.0, 0.0, 0);
        } else {
            long writeStartTime = System.nanoTime();
            Path outputPath = Paths.get("ScanResult_" + config.getMatricNumber() + "_baseline.csv");
            ResultCsvWriter.write(outputPath, validResults, store);
            long writeEndTime = System.nanoTime();

            return new RunReport(outputPath.toString(), (scanEndTime - scanStartTime) / 1_000_000.0,
                    (writeEndTime - writeStartTime) / 1_000_000.0, validResults.size());
        }
    }

    private static RunReport runOptimized(IColumnStore store, QueryConfig config) throws IOException {
        long scanStartTime = System.nanoTime();
        List<ScanResult> validResults = ScanEngine.scanAllValidQueriesOptimized(store, config);
        long scanEndTime = System.nanoTime();

        if (validResults.isEmpty()) {
            System.out.println("No valid (x, y) pairs found. Skipping CSV write.");
            return new RunReport("N/A", (scanEndTime - scanStartTime) / 1_000_000.0, 0.0, 0);
        } else {
            long writeStartTime = System.nanoTime();
            Path outputPath = Paths.get("ScanResult_" + config.getMatricNumber() + "_optimized.csv");
            ResultCsvWriter.write(outputPath, validResults, store);
            long writeEndTime = System.nanoTime();

            return new RunReport(outputPath.toString(), (scanEndTime - scanStartTime) / 1_000_000.0,
                    (writeEndTime - writeStartTime) / 1_000_000.0, validResults.size());
        }
    }

    private static void askAndSaveStore(BufferedReader in, IColumnStore storeObj) throws IOException {
        while (true) {
            System.out.print("Do you want to save this store as a .store file? (y/n): ");
            String line = in.readLine();


            if (line == null) {
                System.out.println("Skipping save.");
                return;
            }


            line = line.trim().toLowerCase();


            if (line.equals("n")) {
                System.out.println("Store not saved.");
                return;
            } else if (line.equals("y")) {
                Path finalPath = storePath.resolve(storeObj instanceof ColumnStore ? "columnstore" : "improvedcolumnstore").resolve(csvFileName);
                if (storeObj instanceof ColumnStore || storeObj instanceof ImprovedColumnStore) {
                    try {
                        storeObj.save(finalPath);
                    System.out.println("Store saved to: " + finalPath.toAbsolutePath());
                    return;
                    } catch (Exception e) {
                        System.out.println("Error during saving: " + e.getMessage());
                        return;
                    }
                } else {
                    System.out.println("This store type does not support saving.");
                    return;
                }
            }


            System.out.println("Please enter y or n.");
        }
    }


    private static IColumnStore askAndLoadStore(BufferedReader in, StoreType storeType) throws IOException {
        System.out.print("Do you want to load a previously saved store? (y/n): ");
        String line = in.readLine();
        if (line == null || !line.trim().equalsIgnoreCase("y")) {
            return null;
        }

        System.out.print("Enter the store date (e.g. 20260424): ");
        String dateText = in.readLine();
        if (dateText == null)
            return null;
        dateText = dateText.trim();

        String subFolder = (storeType == StoreType.NORMAL) ? "columnstore" : "improvedcolumnstore";
        Path finalPath = storePath.resolve(subFolder).resolve(csvFileName);

        try {
            IColumnStore loaded;
            if (storeType == StoreType.NORMAL) {
                loaded = ColumnStore.loadFromStore(finalPath, dateText);
            } else {
                loaded = ImprovedColumnStore.loadFromStore(finalPath, dateText);
            }
            System.out.println("Store loaded successfully from date: " + dateText);
            System.out.println("Total records: " + loaded.size());
            return loaded;
        } catch (IOException e) {
            System.out.println("Could not load store for date '" + dateText + "'");
            System.out.println("Rebuilding from CSV...");
            return null;
        }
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
}