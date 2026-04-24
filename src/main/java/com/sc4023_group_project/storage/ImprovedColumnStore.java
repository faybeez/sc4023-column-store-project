package com.sc4023_group_project.storage;

import java.io.BufferedReader;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.TreeMap;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.sc4023_group_project.storage.IColumnStore;

public class ImprovedColumnStore implements IColumnStore {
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

    private static final Map<String, Integer> TOWN_TO_CODE = new HashMap<>();
    private static final Map<Integer, String> CODE_TO_TOWN = new HashMap<>();

    static {
        TOWN_TO_CODE.put("BEDOK", 0);
        TOWN_TO_CODE.put("BUKIT PANJANG", 1);
        TOWN_TO_CODE.put("CLEMENTI", 2);
        TOWN_TO_CODE.put("CHOA CHU KANG", 3);
        TOWN_TO_CODE.put("HOUGANG", 4);
        TOWN_TO_CODE.put("JURONG WEST", 5);
        TOWN_TO_CODE.put("PASIR RIS", 6);
        TOWN_TO_CODE.put("TAMPINES", 7);
        TOWN_TO_CODE.put("WOODLANDS", 8);
        TOWN_TO_CODE.put("YISHUN", 9);

        CODE_TO_TOWN.put(0, "BEDOK");
        CODE_TO_TOWN.put(1, "BUKIT PANJANG");
        CODE_TO_TOWN.put(2, "CLEMENTI");
        CODE_TO_TOWN.put(3, "CHOA CHU KANG");
        CODE_TO_TOWN.put(4, "HOUGANG");
        CODE_TO_TOWN.put(5, "JURONG WEST");
        CODE_TO_TOWN.put(6, "PASIR RIS");
        CODE_TO_TOWN.put(7, "TAMPINES");
        CODE_TO_TOWN.put(8, "WOODLANDS");
        CODE_TO_TOWN.put(9, "YISHUN");
    }

    private final int size;

    public final int[] startIndex;
    public final int[] yearMonthCode;

    public final int[] town;
    public final int[] flatType;
    public final int[] block;
    public final int[] streetName;
    public final double[] floorAreaSqm;
    public final int[] flatModel;
    public final int[] leaseCommenceDate;
    public final int[] resalePrice;

    public final short[] storeyRangeMin;
    public final short[] storeyRangeMax;
    public final Map<String, Integer> flatTypeMapping;
    public final Map<Integer, String> reverseFlatTypeMapping;
    public final Map<String, Integer> flatModelMapping;
    public final Map<Integer, String> reverseFlatModelMapping;
    public final Map<String, Integer> blockMapping;
    public final Map<Integer, String> reverseBlockMapping;
    public final Map<String, Integer> streetNameMapping;
    public final Map<Integer, String> reverseStreetNameMapping;

    /**
     * Constructor for ImprovedColumnStore.
     * 
     * @param startIndex
     * @param yearMonthCode
     * @param town
     * @param block
     * @param streetName
     * @param storeyRangeMin
     * @param storeyRangeMax
     * @param floorAreaSqm
     * @param flatType
     * @param flatModel
     * @param leaseCommenceDate
     * @param resalePrice
     * @param flatTypeMapping
     * @param reverseFlatTypeMapping
     * @param flatModelMapping
     * @param reverseFlatModelMapping
     * @param blockMapping
     * @param reverseBlockMapping
     * @param streetNameMapping
     * @param reverseStreetNameMapping
     */
    public ImprovedColumnStore(
            int[] startIndex,
            int[] yearMonthCode,
            int[] town,
            int[] block,
            int[] streetName,
            short[] storeyRangeMin,
            short[] storeyRangeMax,
            double[] floorAreaSqm,
            int[] flatType,
            int[] flatModel,
            int[] leaseCommenceDate,
            int[] resalePrice,
            Map<String, Integer> flatTypeMapping,
            Map<Integer, String> reverseFlatTypeMapping,
            Map<String, Integer> flatModelMapping,
            Map<Integer, String> reverseFlatModelMapping,
            Map<String, Integer> blockMapping,
            Map<Integer, String> reverseBlockMapping,
            Map<String, Integer> streetNameMapping,
            Map<Integer, String> reverseStreetNameMapping) {
        this.startIndex = Objects.requireNonNull(startIndex, "startIndex cannot be null");
        this.yearMonthCode = Objects.requireNonNull(yearMonthCode, "yearMonthCode cannot be null");
        this.town = Objects.requireNonNull(town, "town cannot be null");
        this.block = Objects.requireNonNull(block, "block cannot be null");
        this.streetName = Objects.requireNonNull(streetName, "streetName cannot be null");
        this.storeyRangeMin = Objects.requireNonNull(storeyRangeMin, "storeyRangeMin cannot be null");
        this.storeyRangeMax = Objects.requireNonNull(storeyRangeMax, "storeyRangeMax cannot be null");
        this.floorAreaSqm = Objects.requireNonNull(floorAreaSqm, "floorAreaSqm cannot be null");
        this.flatType = Objects.requireNonNull(flatType, "flatType cannot be null");
        this.flatModel = Objects.requireNonNull(flatModel, "flatModel cannot be null");
        this.leaseCommenceDate = Objects.requireNonNull(leaseCommenceDate, "leaseCommenceDate cannot be null");
        this.resalePrice = Objects.requireNonNull(resalePrice, "resalePrice cannot be null");
        this.flatTypeMapping = Objects.requireNonNull(flatTypeMapping, "flatTypeMapping cannot be null");
        this.reverseFlatTypeMapping = Objects.requireNonNull(reverseFlatTypeMapping,
                "reverseFlatTypeMapping cannot be null");
        this.flatModelMapping = Objects.requireNonNull(flatModelMapping, "flatModelMapping cannot be null");
        this.reverseFlatModelMapping = Objects.requireNonNull(reverseFlatModelMapping,
                "reverseFlatModelMapping cannot be null");
        this.blockMapping = Objects.requireNonNull(blockMapping, "blockMapping cannot be null");
        this.reverseBlockMapping = Objects.requireNonNull(reverseBlockMapping,
                "reverseBlockMapping cannot be null");
        this.streetNameMapping = Objects.requireNonNull(streetNameMapping, "streetNameMapping cannot be null");
        this.reverseStreetNameMapping = Objects.requireNonNull(reverseStreetNameMapping,
                "reverseStreetNameMapping cannot be null");

        validateSameLength(
                this.yearMonthCode,
                this.town,
                this.block,
                this.streetName,
                this.storeyRangeMin,
                this.storeyRangeMax,
                this.floorAreaSqm,
                this.flatType,
                this.flatModel,
                this.leaseCommenceDate,
                this.resalePrice);

        this.size = this.yearMonthCode.length;
    }

    /**
     * Given a town code, returns the corresponding town name using the reverse
     * mapping. If the code does not exist, returns "UNKNOWN".
     * 
     * @param townCode
     * @return string town name or "UNKNOWN"
     */
    public String getTownNameByCode(int townCode) {
        return CODE_TO_TOWN.getOrDefault(townCode, "UNKNOWN");
    }

    /**
     * Given a block code, returns the corresponding block name using the reverse
     * mapping. If the code does not exist, returns "UNKNOWN".
     * 
     * @param blockCode
     * @return string block name or "UNKNOWN"
     */
    public String getBlockNameByCode(int blockCode) {
        return reverseBlockMapping.getOrDefault(blockCode, "UNKNOWN");
    }

    /**
     * Given a street code, returns the corresponding street name using the reverse
     * mapping. If the code does not exist, returns "UNKNOWN".
     * 
     * @param streetCode
     * @return string street name or "UNKNOWN"
     */
    public String getStreetNameByCode(int streetCode) {
        return reverseStreetNameMapping.getOrDefault(streetCode, "UNKNOWN");
    }

    /**
     * Returns the number of rows in the column store (i.e. the number of property
     * transactions)
     * 
     * @return int number of rows in the column store
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Given a row index, returns the year and month as an int array where index 0
     * is year and index 1 is month (1-12)
     * 
     * @param row int
     * @return int[year, month]
     *         month 1 = JAN, 12 = DEC
     */
    public int[] getYearMonth(int row) {
        int code = yearMonthCode[row];
        return parseYearMonthCode(code);
    }

    public static ImprovedColumnStore load(Path csvPath) throws IOException {
        int rowCount = countDataRows(csvPath);

        if (rowCount == 0) {
            throw new IllegalArgumentException("CSV file has no data rows");
        }

        int[] yearMonthCodes = new int[rowCount];

        int[] towns = new int[rowCount];
        int[] flatTypes = new int[rowCount];
        int[] blocks = new int[rowCount];
        int[] streetNames = new int[rowCount];
        short[] storeyMins = new short[rowCount];
        short[] storeyMaxs = new short[rowCount];
        double[] floorAreas = new double[rowCount];
        int[] flatModels = new int[rowCount];
        int[] leaseCommenceDates = new int[rowCount];
        int[] resalePrices = new int[rowCount];
        Map<String, Integer> flatTypeMapping = new HashMap<>();
        Map<Integer, String> reverseFlatTypeMapping = new HashMap<>();
        Map<String, Integer> flatModelMapping = new HashMap<>();
        Map<Integer, String> reverseFlatModelMapping = new HashMap<>();
        Map<String, Integer> blockMapping = new HashMap<>();
        Map<Integer, String> reverseBlockMapping = new HashMap<>();
        Map<String, Integer> streetNameMapping = new HashMap<>();
        Map<Integer, String> reverseStreetNameMapping = new HashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            String line = reader.readLine(); // skip header

            int rowIndex = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                // check fields count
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

                int parsedMonth = monthTextToNumber(monthYear[0].trim());
                int parsedYear = 2000 + Integer.parseInt(monthYear[1].trim());

                yearMonthCodes[rowIndex] = toYearMonthCode(parsedYear, parsedMonth);

                String storeyRange = fields[STOREY_RANGE_COLUMN].trim();
                short[] storeyRangePair = parseStoreyRange(storeyRange);

                towns[rowIndex] = addToMapping(TOWN_TO_CODE, CODE_TO_TOWN, fields[TOWN_COLUMN].trim());
                flatTypes[rowIndex] = addToMapping(flatTypeMapping, reverseFlatTypeMapping,
                        fields[FLAT_TYPE_COLUMN].trim());
                blocks[rowIndex] = addToMapping(blockMapping, reverseBlockMapping,
                        fields[BLOCK_COLUMN].trim());
                streetNames[rowIndex] = addToMapping(streetNameMapping, reverseStreetNameMapping,
                        fields[STREET_NAME_COLUMN].trim());
                storeyMins[rowIndex] = storeyRangePair[0];
                storeyMaxs[rowIndex] = storeyRangePair[1];
                floorAreas[rowIndex] = Double.parseDouble(fields[FLOOR_AREA_COLUMN].trim());
                flatModels[rowIndex] = addToMapping(flatModelMapping, reverseFlatModelMapping,
                        fields[FLAT_MODEL_COLUMN].trim());
                leaseCommenceDates[rowIndex] = Integer.parseInt(fields[LEASE_COMMENCE_DATE_COLUMN].trim());
                resalePrices[rowIndex] = (int) Math.round(Double.parseDouble(fields[RESALE_PRICE_COLUMN].trim()));

                rowIndex++;
            }
        }
        int n = rowCount; // or rowIndex if you want to be extra safe
        int[][] orderAndStartIndex = buildOrder(yearMonthCodes, n);
        int[] order = orderAndStartIndex[0];
        int[] startIndex = orderAndStartIndex[1];

        // Allocate sorted columns
        int[] yearMonthCodes2 = new int[n];

        int[] towns2 = new int[n];
        int[] flatTypes2 = new int[n];
        int[] blocks2 = new int[n];
        int[] streetNames2 = new int[n];
        short[] storeyMins2 = new short[n];
        short[] storeyMaxs2 = new short[n];
        double[] floorAreas2 = new double[n];
        int[] flatModels2 = new int[n];
        int[] leaseCommenceDates2 = new int[n];
        int[] resalePrices2 = new int[n];

        // Rearrange according to new order
        for (int newIdx = 0; newIdx < n; newIdx++) {
            int oldIdx = order[newIdx];

            yearMonthCodes2[newIdx] = yearMonthCodes[oldIdx];

            towns2[newIdx] = towns[oldIdx];
            flatTypes2[newIdx] = flatTypes[oldIdx];
            blocks2[newIdx] = blocks[oldIdx];
            streetNames2[newIdx] = streetNames[oldIdx];
            storeyMins2[newIdx] = storeyMins[oldIdx];
            storeyMaxs2[newIdx] = storeyMaxs[oldIdx];
            floorAreas2[newIdx] = floorAreas[oldIdx];
            flatModels2[newIdx] = flatModels[oldIdx];
            leaseCommenceDates2[newIdx] = leaseCommenceDates[oldIdx];
            resalePrices2[newIdx] = resalePrices[oldIdx];
        }

        // Replace originals with sorted versions
        yearMonthCodes = yearMonthCodes2;

        towns = towns2;
        flatTypes = flatTypes2;
        blocks = blocks2;
        streetNames = streetNames2;
        storeyMins = storeyMins2;
        storeyMaxs = storeyMaxs2;
        floorAreas = floorAreas2;
        flatModels = flatModels2;
        leaseCommenceDates = leaseCommenceDates2;
        resalePrices = resalePrices2;

        return new ImprovedColumnStore(
                startIndex,
                yearMonthCodes,
                towns,
                blocks,
                streetNames,
                storeyMins,
                storeyMaxs,
                floorAreas,
                flatTypes,
                flatModels,
                leaseCommenceDates,
                resalePrices,
                flatTypeMapping,
                reverseFlatTypeMapping,
                flatModelMapping,
                reverseFlatModelMapping,
                blockMapping,
                reverseBlockMapping,
                streetNameMapping,
                reverseStreetNameMapping);
    }

    public void save(Path csvPath) throws IOException {
        String dateText = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STARTINDEX"), startIndex);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "YEARMONTHCODE"), yearMonthCode);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWN"), town);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATTYPE"), flatType);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "BLOCK"), block);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STREETNAME"), streetName);
        writeShortColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STOREYRANGEMIN"), storeyRangeMin);
        writeShortColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STOREYRANGEMAX"), storeyRangeMax);
        writeDoubleColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLOORAREASQM"), floorAreaSqm);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATMODEL"), flatModel);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "LEASECOMMENCEDATE"), leaseCommenceDate);
        writeIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "RESALEPRICE"), resalePrice);
        writeMapping(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWNMAPPING"), TOWN_TO_CODE);
        writeMapping(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATTYPEMAPPING"), flatTypeMapping);
        writeMapping(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATMODELMAPPING"), flatModelMapping);
        writeMapping(IColumnStore.toColumnStorePath(csvPath, dateText, "BLOCKMAPPING"), blockMapping);
        writeMapping(IColumnStore.toColumnStorePath(csvPath, dateText, "STREETNAMEMAPPING"), streetNameMapping);
    }

    public static ImprovedColumnStore loadFromStore(Path csvPath, String dateText) throws IOException {
        // load columns
        int[] startIndex = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STARTINDEX"));
        int[] yearMonthCodes = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "YEARMONTHCODE"));
        int[] towns = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "TOWN"));
        int[] flatTypes = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATTYPE"));
        int[] blocks = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "BLOCK"));
        int[] streetNames = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STREETNAME"));
        short[] storeyMins = IColumnStore.readShortColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STOREYRANGEMIN"));
        short[] storeyMaxs = IColumnStore.readShortColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "STOREYRANGEMAX"));
        double[] floorAreas = IColumnStore.readDoubleColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLOORAREASQM"));
        int[] flatModels = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "FLATMODEL"));
        int[] leaseCommenceDates = IColumnStore.readIntColumn(
                IColumnStore.toColumnStorePath(csvPath, dateText, "LEASECOMMENCEDATE"));
        int[] resalePrices = IColumnStore.readIntColumn(IColumnStore.toColumnStorePath(csvPath, dateText, "RESALEPRICE"));

        // load forward mappings
        Map<String, Integer> townMapping = IColumnStore.readMapping(
                IColumnStore.toColumnStorePath(csvPath, dateText, "TOWNMAPPING"));
        Map<String, Integer> flatTypeMapping = IColumnStore.readMapping(
                IColumnStore.toColumnStorePath(csvPath, dateText, "FLATTYPEMAPPING"));
        Map<String, Integer> flatModelMapping = IColumnStore.readMapping(
                IColumnStore.toColumnStorePath(csvPath, dateText, "FLATMODELMAPPING"));
        Map<String, Integer> blockMapping = IColumnStore.readMapping(
                IColumnStore.toColumnStorePath(csvPath, dateText, "BLOCKMAPPING"));
        Map<String, Integer> streetNameMapping = IColumnStore.readMapping(
                IColumnStore.toColumnStorePath(csvPath, dateText, "STREETNAMEMAPPING"));

        // rebuild reverse mappings
        Map<Integer, String> reverseFlatTypeMapping = IColumnStore.reverseOf(flatTypeMapping);
        Map<Integer, String> reverseFlatModelMapping = IColumnStore.reverseOf(flatModelMapping);
        Map<Integer, String> reverseBlockMapping = IColumnStore.reverseOf(blockMapping);
        Map<Integer, String> reverseStreetNameMapping = IColumnStore.reverseOf(streetNameMapping);

        // merge loaded town mapping into the static maps
        townMapping.forEach((k, v) -> {
            TOWN_TO_CODE.put(k, v);
            CODE_TO_TOWN.put(v, k);
        });

        return new ImprovedColumnStore(
                startIndex,
                yearMonthCodes,
                towns,
                blocks,
                streetNames,
                storeyMins,
                storeyMaxs,
                floorAreas,
                flatTypes,
                flatModels,
                leaseCommenceDates,
                resalePrices,
                flatTypeMapping,
                reverseFlatTypeMapping,
                flatModelMapping,
                reverseFlatModelMapping,
                blockMapping,
                reverseBlockMapping,
                streetNameMapping,
                reverseStreetNameMapping);
    }

    /**
     * Returns an array "order" where order[newIndex] = oldIndex, such that
     * yearMonthCodes[order[0..n-1]] is sorted ascending.
     * Stable: preserves original order for ties (same yearMonthCode).
     */
    private static int[][] buildOrder(int[] yearMonthCodes, int n) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (int i = 0; i < n; i++) {
            int c = yearMonthCodes[i];
            if (c < min)
                min = c;
            if (c > max)
                max = c;
        }

        int range = max - min + 1;
        int[] counts = new int[range]; // amount of entries for each yearMonthCode

        for (int i = 0; i < n; i++) {
            counts[yearMonthCodes[i] - min]++;
        }

        int sum = 0;
        for (int r = 0; r < range; r++) {
            int tmp = counts[r];
            counts[r] = sum;
            sum += tmp;
        }

        int[] startIndex = new int[range];
        startIndex[0] = 0;

        for (int r = 1; r < range; r++) {
            startIndex[r] = counts[r] + startIndex[r - 1];
        }

        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            int bucket = yearMonthCodes[i] - min;
            int pos = counts[bucket]++;
            order[pos] = i;
        }

        return new int[][] { order, startIndex };
    }

    /**
     * 
     * @param yearMonthCode
     * @return int[year, month]
     *         month 1 = JAN, 12 = DEC
     */
    private int[] parseYearMonthCode(int yearMonthCode) {
        int year = yearMonthCode / 12;
        int month = (yearMonthCode % 12) + 1;

        return new int[] { year, month };
    }

    /**
     * Checks if a key exists in the mapping and adds it if not present, then
     * returns its code.
     *
     * @param mapping        the map to update
     * @param reverseMapping the reverse map to update
     * @param key            the key to check or add
     * @return the code for the key
     */
    private static int addToMapping(Map<String, Integer> mapping, Map<Integer, String> reverseMapping, String key) {
        if (!mapping.containsKey(key)) {
            int code = mapping.size();
            mapping.put(key, code);
            reverseMapping.put(code, key);
            return code;
        } else {
            return mapping.get(key);
        }
    }

    /**
     * Parses a storey range string in the format "minTOmax" and returns an array of
     * two shorts: [min, max].
     * 
     * @param storeyRange
     * @return short[2] where index 0 is min and index 1 is max storey
     * @throws IllegalArgumentException if the input format is invalid or if min is
     *                                  greater than max
     */
    private static short[] parseStoreyRange(String storeyRange) throws IllegalArgumentException {
        String[] parts = storeyRange.split("TO");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid storey range: " + storeyRange);
        }

        short min = Short.parseShort(parts[0].trim());
        short max = Short.parseShort(parts[1].trim());

        if (min > max) {
            throw new IllegalArgumentException("Storey range min cannot be greater than max: " + storeyRange);
        }

        return new short[] { min, max };
    }

    /**
     * Counts the number of non-empty data rows in the CSV file (excluding header).
     * 
     * @param csvPath
     * @return int count of data rows
     * @throws IOException if an I/O error occurs reading from the file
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
     * Helper method to convert month text (e.g. "JAN") to month number (0-11)
     * 
     * @param monthText
     * @return int month number where JAN=0, DEC=11
     * @throws IllegalArgumentException if the month text is invalid
     */
    private static int monthTextToNumber(String monthText) throws IllegalArgumentException {
        return switch (monthText.toUpperCase()) {
            case "JAN" -> 0;
            case "FEB" -> 1;
            case "MAR" -> 2;
            case "APR" -> 3;
            case "MAY" -> 4;
            case "JUN" -> 5;
            case "JUL" -> 6;
            case "AUG" -> 7;
            case "SEP" -> 8;
            case "OCT" -> 9;
            case "NOV" -> 10;
            case "DEC" -> 11;
            default -> throw new IllegalArgumentException("Invalid month name: " + monthText);
        };
    }

    /**
     * Converts a year and month to an integer code where year is multiplied by 12
     * and month is added (JAN=0, DEC=11).
     * For example, JAN 2000 would be 2000*12 + 0 = 24000, and DEC 2020 would be
     * 2020*12 + 11 = 24251.
     * 
     * @param year
     * @param month
     * @return int code representing the year and month
     */
    private static int toYearMonthCode(int year, int month) {
        return year * 12 + (month);
    }

    /**
     * Validates that all input arrays have the same length.
     * 
     * @param arrays
     * @throws IllegalArgumentException if any of the arrays have different lengths
     *                                  or if an unsupported type is passed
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
     * Gets the length of the given array. Supports int, double, string, short, and
     * map types.
     * 
     * @param array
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
        if (array instanceof short[] shorts) {
            return shorts.length;
        }
        if (array instanceof Map<?, ?> map) {
            return map.size();
        }

        throw new IllegalArgumentException("Unsupported array type or map type: " + array.getClass().getName());
    }

}