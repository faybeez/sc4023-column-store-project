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

public class App {
    public static void main(String[] args) throws IOException {
        Path csvPath = Paths.get("data", "ResalePricesSingapore.csv");
        ColumnStore store = ColumnStore.load(csvPath);

        System.out.println("ColumnStore created successfully.");
        System.out.println("Total records: " + store.size());

        if (args.length == 0) {
            System.out.println("No matric number provided. Example usage:");
            System.out.println("mvn exec:java \"-Dexec.args=A5656567B\"");
            return;
        }

        QueryConfig config = MatricQueryParser.parse(args[0]);
        System.out.println(config);

        List<ScanResult> validResults = ScanEngine.scanAllValidQueries(store, config);
        System.out.println("Number of valid (x, y) pairs: " + validResults.size());

        Path outputPath = Paths.get("ScanResult_" + config.getMatricNumber() + ".csv");
        ResultCsvWriter.write(outputPath, validResults, store);

        System.out.println("Output CSV written to: " + outputPath.toAbsolutePath());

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
}