package com.sc4023_group_project.storage;

import java.util.Objects;

public class ColumnStore {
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
        return month.length;
    }
}
