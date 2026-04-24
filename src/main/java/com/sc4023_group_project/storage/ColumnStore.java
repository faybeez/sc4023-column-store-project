package com.sc4023_group_project.storage;

import java.io.BufferedReader;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import com.sc4023_group_project.storage.IColumnStore;

public class ColumnStore implements IColumnStore {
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

    private static final Map<String, Integer> TOWN_TO_CODE = Map.of(
            "BEDOK", 0,
            "BUKIT PANJANG", 1,
            "CLEMENTI", 2,
            "CHOA CHU KANG", 3,
            "HOUGANG", 4,
            "JURONG WEST", 5,
            "PASIR RIS", 6,
            "TAMPINES", 7,
            "WOODLANDS", 8,
            "YISHUN", 9);

    private final int size;

    public final int[] month;
    public final int[] year;
    public final int[] yearMonthCode;
    public final int[] townCode;
    public final String[] town;
    public final String[] flatType;
    public final String[] block;
    public final String[] streetName;
    public final String[] storeyRange;
    public final double[] floorAreaSqm;
    public final String[] flatModel;
    public final int[] leaseCommenceDate;
    public final int[] resalePrice;

    /**
     * Constructor for ColumnStore
     * 
     * @param month
     * @param year
     * @param yearMonthCode
     * @param townCode
     * @param town
     * @param flatType
     * @param block
     * @param streetName
     * @param storeyRange
     * @param floorAreaSqm
     * @param flatModel
     * @param leaseCommenceDate
     * @param resalePrice
     */
    public ColumnStore(
            int[] month,
            int[] year,
            int[] yearMonthCode,
            int[] townCode,
            String[] town,
            String[] flatType,
            String[] block,
            String[] streetName,
            String[] storeyRange,
            double[] floorAreaSqm,
            String[] flatModel,
            int[] leaseCommenceDate,
            int[] resalePrice) {
        this.month = Objects.requireNonNull(month, "month cannot be null");
        this.year = Objects.requireNonNull(year, "year cannot be null");
        this.yearMonthCode = Objects.requireNonNull(yearMonthCode, "yearMonthCode cannot be null");
        this.townCode = Objects.requireNonNull(townCode, "townCode cannot be null");

        this.town = Objects.requireNonNull(town, "town cannot be null");
        this.flatType = Objects.requireNonNull(flatType, "flatType cannot be null");
        this.block = Objects.requireNonNull(block, "block cannot be null");
        this.streetName = Objects.requireNonNull(streetName, "streetName cannot be null");
        this.storeyRange = Objects.requireNonNull(storeyRange, "storeyRange cannot be null");
        this.floorAreaSqm = Objects.requireNonNull(floorAreaSqm, "floorAreaSqm cannot be null");
        this.flatModel = Objects.requireNonNull(flatModel, "flatModel cannot be null");
        this.leaseCommenceDate = Objects.requireNonNull(leaseCommenceDate, "leaseCommenceDate cannot be null");
        this.resalePrice = Objects.requireNonNull(resalePrice, "resalePrice cannot be null");

        validateSameLength(
                this.month,
                this.year,
                this.yearMonthCode,
                this.townCode,
                this.town,
                this.flatType,
                this.block,
                this.streetName,
                this.storeyRange,
                this.floorAreaSqm,
                this.flatModel,
                this.leaseCommenceDate,
                this.resalePrice);

        this.size = this.month.length;
    }

    /**
     * Returns the number of rows in the ColumnStore
     * 
     * @return int number of rows
     */
    @Override
    public int size() {
        return this.size;
    }

    /**
     * Loads data from a CSV file into a ColumnStore instance
     * 
     * @param csvPath
     * @return ColumnStore instance loaded with data from the CSV file at the given
     *         path
     * @throws IOException if there is an error reading the file
     */
    public static ColumnStore load(Path csvPath) throws IOException {
        int rowCount = countDataRows(csvPath);

        if (rowCount == 0) {
            throw new IllegalArgumentException("CSV file has no data rows");
        }

        int[] months = new int[rowCount];
        int[] years = new int[rowCount];
        int[] yearMonthCodes = new int[rowCount];
        int[] townCodes = new int[rowCount];

        String[] towns = new String[rowCount];
        String[] flatTypes = new String[rowCount];
        String[] blocks = new String[rowCount];
        String[] streetNames = new String[rowCount];
        String[] storeyRanges = new String[rowCount];
        double[] floorAreas = new double[rowCount];
        String[] flatModels = new String[rowCount];
        int[] leaseCommenceDates = new int[rowCount];
        int[] resalePrices = new int[rowCount];

        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            String line = reader.readLine(); // skip header

            int rowIndex = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] fields = line.split(",", -1);
                if (fields.length != EXPECTED_FIELD_COUNT) {
                    throw new IllegalArgumentException(
                            "Expected " + EXPECTED_FIELD_COUNT + " columns but found " + fields.length + " in line: "
                                    + line);
                }

                String[] monthYear = fields[DATE_COLUMN].trim().split("-");
                if (monthYear.length != 2) {
                    throw new IllegalArgumentException("Invalid month value: " + fields[DATE_COLUMN]);
                }

                int parsedMonth = toMonthNumber(monthYear[0].trim());
                int parsedYear = 2000 + Integer.parseInt(monthYear[1].trim());

                String townValue = fields[TOWN_COLUMN].trim();
                String normalizedTown = normalizeTown(townValue);

                months[rowIndex] = parsedMonth;
                years[rowIndex] = parsedYear;
                yearMonthCodes[rowIndex] = toYearMonthCode(parsedYear, parsedMonth);
                townCodes[rowIndex] = TOWN_TO_CODE.getOrDefault(normalizedTown, -1);

                towns[rowIndex] = townValue;
                flatTypes[rowIndex] = fields[FLAT_TYPE_COLUMN].trim();
                blocks[rowIndex] = fields[BLOCK_COLUMN].trim();
                streetNames[rowIndex] = fields[STREET_NAME_COLUMN].trim();
                storeyRanges[rowIndex] = fields[STOREY_RANGE_COLUMN].trim();
                floorAreas[rowIndex] = Double.parseDouble(fields[FLOOR_AREA_COLUMN].trim());
                flatModels[rowIndex] = fields[FLAT_MODEL_COLUMN].trim();
                leaseCommenceDates[rowIndex] = Integer.parseInt(fields[LEASE_COMMENCE_DATE_COLUMN].trim());
                resalePrices[rowIndex] = (int) Math.round(Double.parseDouble(fields[RESALE_PRICE_COLUMN].trim()));

                rowIndex++;
            }
        }

        return new ColumnStore(
                months,
                years,
                yearMonthCodes,
                townCodes,
                towns,
                flatTypes,
                blocks,
                streetNames,
                storeyRanges,
                floorAreas,
                flatModels,
                leaseCommenceDates,
                resalePrices);
    }

    /**
     * Saves the ColumnStore data to a binary file at the given path
     * 
     * @param storePath path to save the ColumnStore data
     * @throws IOException if there is an error writing to the file
     */
    public void save(Path csvPath) throws IOException {
        String dateText = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "MONTH"), month);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "YEAR"), year);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "YEARMONTHCODE"), yearMonthCode);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWNCODE"), townCode);
        writeStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWN"), town);
        writeStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATTYPE"), flatType);
        writeStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "BLOCK"), block);
        writeStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STREETNAME"), streetName);
        writeStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STOREYRANGE"), storeyRange);
        writeDoubleColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLOORAREASQM"), floorAreaSqm);
        writeStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATMODEL"), flatModel);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "LEASECOMMENCEDATE"), leaseCommenceDate);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "RESALEPRICE"), resalePrice);

    }

    /**
     * Loads a ColumnStore instance from a binary file at the given path
     * 
     * @param storePath
     * @return
     * @throws IOException
     */
    public static ColumnStore loadFromStore(Path csvPath, String dateText) throws IOException {

        int[] month = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "MONTH"));
        int[] year = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "YEAR"));
        int[] yearMonthCode = IColumnStore
                .readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "YEARMONTHCODE"));
        int[] townCode = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWNCODE"));

        String[] town = IColumnStore.readStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWN"));
        String[] flatType = IColumnStore
                .readStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATTYPE"));
        String[] block = IColumnStore.readStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "BLOCK"));
        String[] streetName = IColumnStore
                .readStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STREETNAME"));
        String[] storeyRange = IColumnStore
                .readStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STOREYRANGE"));
        double[] floorAreaSqm = IColumnStore
                .readDoubleColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLOORAREASQM"));
        String[] flatModel = IColumnStore
                .readStringColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATMODEL"));
        int[] leaseCommenceDate = IColumnStore
                .readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "LEASECOMMENCEDATE"));
        int[] resalePrice = IColumnStore
                .readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "RESALEPRICE"));

        return new ColumnStore(
                month,
                year,
                yearMonthCode,
                townCode,
                town,
                flatType,
                block,
                streetName,
                storeyRange,
                floorAreaSqm,
                flatModel,
                leaseCommenceDate,
                resalePrice);
    }

    /**
     * Counts the number of data rows in the CSV file (excluding the header and
     * empty lines)
     * 
     * @param csvPath
     * @return
     * @throws IOException
     */
    private static int countDataRows(Path csvPath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            int count = 0;
            String line = reader.readLine(); // skip header

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    count++;
                }
            }
            return count;
        }
    }

    /**
     * Converts a month name (e.g. "JAN", "FEB") to its corresponding month number
     * (1-12)
     * 
     * @param monthText
     * @return int month number corresponding to the given month name
     */
    private static int toMonthNumber(String monthText) {
        return switch (monthText.toUpperCase()) {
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

    /**
     * Converts a year and month to a single integer code for easier comparison
     * (e.g. 2020-01 -> 2020*12 + (1-1) = 24240)
     * In the integer code, year is multiplied by 12; month is added where Jan = 0,
     * Feb = 1...
     * 
     * @param year
     * @param month
     * @return int code representing the year and month
     */
    private static int toYearMonthCode(int year, int month) {
        return year * 12 + month - 1;
    }

    /**
     * Normalizes a town name by trimming whitespace and converting to uppercase
     * (e.g. " Bedok " -> "BEDOK")
     * 
     * @param town
     * @return string normalized town name
     */
    private static String normalizeTown(String town) {
        return town.trim().toUpperCase();
    }

    /**
     * Validates that all input arrays have the same length
     * 
     * @param arrays variable number of arrays to validate
     * @throws IllegalArgumentException if any of the arrays have different lengths
     */
    private void validateSameLength(Object... arrays) throws IllegalArgumentException {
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

    /**
     * Helper method to get the length of an array (supports int[], double[], and
     * String[])
     * 
     * @param array - supports int, double, and String arrays
     * @return int length of the array
     * @throws IllegalArgumentException if the array type is not supported
     */
    private int getLength(Object array) throws IllegalArgumentException {
        if (array instanceof int[] ints) {
            return ints.length;
        }
        if (array instanceof double[] doubles) {
            return doubles.length;
        }
        if (array instanceof String[] strings) {
            return strings.length;
        }

        throw new IllegalArgumentException("Unsupported array type");
    }
}