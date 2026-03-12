package com.sc4023_group_project.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ColumnStore {
    private static final int EXPECTED_FIELD_COUNT = 10;
    private static final int DATE_COLUMN = 0;
    private static final int TOWN_COLUMN = 1;
    private static final int FLAT_TYPE_COLUMN = 2;
    private static final int BLOCK_COLUMN = 3;
    private static final int STREET_NAME_COLUMN = 4;
    private static final int STOREY_RANGE_COLUMN = 5;
    private static final int FLOOR_AREA_COLUMN = 6;
    private static final int FLAT_MODEL_COLUMN = 7;
    private static final int LEASE_COMMENCE_DATE_COLUMN = 8;
    private static final int RESALE_PRICE_COLUMN = 9;

    private final int size;

    public final int[] month;
    public final int[] year;
    public final String[] town;
    public final String[] flatType;
    public final String[] block;
    public final String[] streetName;
    public final String[] storeyRange;
    public final int[] floorAreaSqm;
    public final String[] flatModel;
    public final int[] leaseCommenceDate;
    public final int[] resalePrice;

    // optimising considerations: hashmap for town, flattype, block, streetname, flatmodel - storey range stored in two ints (lower and upper)

    public ColumnStore(int[] month, int[] year, String[] town, String[] flatType, String[] block, String[] streetName, String[] storeyRange, int[] floorAreaSqm, String[] flatModel, int[] leaseCommenceDate, int[] resalePrice) {
        this.month = Objects.requireNonNull(month, "month cannot be null");
        this.year = Objects.requireNonNull(year, "year cannot be null");
        this.town = Objects.requireNonNull(town, "town cannot be null");
        this.flatType = Objects.requireNonNull(flatType, "flatType cannot be null");
        this.block = Objects.requireNonNull(block, "block cannot be null");
        this.streetName = Objects.requireNonNull(streetName, "streetName cannot be null");
        this.storeyRange = Objects.requireNonNull(storeyRange, "storeyRange cannot be null");
        this.floorAreaSqm = Objects.requireNonNull(floorAreaSqm, "floorAreaSqm cannot be null");
        this.flatModel = Objects.requireNonNull(flatModel, "flatModel cannot be null");
        this.leaseCommenceDate = Objects.requireNonNull(leaseCommenceDate, "leaseCommenceDate cannot be null");
        this.resalePrice = Objects.requireNonNull(resalePrice, "resalePrice cannot be null");

        validateSameLength(this.month, this.year, this.town, this.flatType, this.block, this.streetName, this.storeyRange, this.floorAreaSqm, this.flatModel, this.leaseCommenceDate, this.resalePrice);

        this.size = this.month.length;
    }

    public static ColumnStore load(Path csvPath) throws IOException {
        List<String> lines = Files.readAllLines(csvPath);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV file is empty");
        }

        List<String> dataLines = new ArrayList<>();
        for (int lineIndex = 1; lineIndex < lines.size(); lineIndex++) {
            String line = lines.get(lineIndex).trim();
            if (!line.isEmpty()) {
                dataLines.add(line);
            }
        }

        int[] months = new int[dataLines.size()];
        int[] years = new int[dataLines.size()];
        String[] towns = new String[dataLines.size()];
        String[] flatTypes = new String[dataLines.size()];
        String[] blocks = new String[dataLines.size()];
        String[] streetNames = new String[dataLines.size()];
        String[] storeyRanges = new String[dataLines.size()];
        int[] floorAreas = new int[dataLines.size()];
        String[] flatModels = new String[dataLines.size()];
        int[] leaseCommenceDates = new int[dataLines.size()];
        int[] resalePrices = new int[dataLines.size()];

        for (int rowIndex = 0; rowIndex < dataLines.size(); rowIndex++) {
            String line = dataLines.get(rowIndex);
            String[] fields = line.split(",", -1);
            if (fields.length != EXPECTED_FIELD_COUNT) {
                throw new IllegalArgumentException(
                        "Expected " + EXPECTED_FIELD_COUNT + " columns but found " + fields.length + " in line: " + line
                );
            }

            String[] monthYear = fields[DATE_COLUMN].trim().split("-");
            if (monthYear.length != 2) {
                throw new IllegalArgumentException("Invalid month value: " + fields[DATE_COLUMN]);
            }

            months[rowIndex] = toMonthNumber(monthYear[0]);
            towns[rowIndex] = fields[TOWN_COLUMN].trim();
            flatTypes[rowIndex] = fields[FLAT_TYPE_COLUMN].trim();
            blocks[rowIndex] = fields[BLOCK_COLUMN].trim();
            streetNames[rowIndex] = fields[STREET_NAME_COLUMN].trim();
            storeyRanges[rowIndex] = fields[STOREY_RANGE_COLUMN].trim();
            flatModels[rowIndex] = fields[FLAT_MODEL_COLUMN].trim();
            years[rowIndex] = 2000 + Integer.parseInt(monthYear[1].trim());
            floorAreas[rowIndex] = (int) Math.round(Double.parseDouble(fields[FLOOR_AREA_COLUMN].trim()));
            leaseCommenceDates[rowIndex] = Integer.parseInt(fields[LEASE_COMMENCE_DATE_COLUMN].trim());
            resalePrices[rowIndex] = (int) Math.round(Double.parseDouble(fields[RESALE_PRICE_COLUMN].trim()));
        }

        return new ColumnStore(months, years, towns, flatTypes, blocks, streetNames, storeyRanges, floorAreas, flatModels, leaseCommenceDates, resalePrices
        );
    }

    private static int toMonthNumber(String monthText) {
        return switch (monthText.trim().toUpperCase()) {
            case "JAN" -> 1;
            case "FEB" -> 2;
            case "MAR" -> 3;
            case "APR" -> 4;
            case "MAY" -> 5;
            case "JUN" -> 6;
            case "JUL" -> 7;
            case "AUG" -> 8;
            case "SEP" -> 9;
            case "OCT" -> 10;
            case "NOV" -> 11;
            case "DEC" -> 12;
            default -> throw new IllegalArgumentException("Invalid month name: " + monthText);
        };
    }

    private void validateSameLength(Object... arrays) {
        if (arrays.length == 0) {
            return;
        }
        int expectedLength = getLength(arrays[0]);
        for (Object array : arrays) {
            if (getLength(array) != expectedLength) {
                throw new IllegalArgumentException("All input arrays must have the same length");
            }
        }
    }

    private int getLength(Object array) {
        if (array instanceof int[] ints) {
            return ints.length;
        }
        if (array instanceof String[] strings) {
            return strings.length;
        }
        throw new IllegalArgumentException("Unsupported array type");
    }

    public int size() {
        return size;
    }
}
