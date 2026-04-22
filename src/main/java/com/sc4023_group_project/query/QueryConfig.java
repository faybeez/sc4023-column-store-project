package com.sc4023_group_project.query;

import java.util.Arrays;
import java.util.Objects;

public class QueryConfig {
    private final String matricNumber;
    private final int targetYear;
    private final String startMonth;
    private final int startYearMonthCode;
    private final int[] allowedTownCodes;
    private final String[] allowedTownNames;
    private final boolean[] allowedTownMask;

    public QueryConfig(
            String matricNumber,
            int targetYear,
            int startMonth,
            int[] allowedTownCodes,
            String[] allowedTownNames
    ) {
        this.matricNumber = Objects.requireNonNull(matricNumber, "matricNumber cannot be null");
        this.targetYear = targetYear;
        this.startMonth = numberToMonth(startMonth);
        this.startYearMonthCode = toYearMonthCode(targetYear, startMonth);
        this.allowedTownCodes = Objects.requireNonNull(allowedTownCodes, "allowedTownCodes cannot be null").clone();
        this.allowedTownNames = Objects.requireNonNull(allowedTownNames, "allowedTownNames cannot be null").clone();

        if (this.allowedTownCodes.length != this.allowedTownNames.length) {
            throw new IllegalArgumentException("allowedTownCodes and allowedTownNames must have the same length");
        }

        this.allowedTownMask = new boolean[10];
        for (int townCode : this.allowedTownCodes) {
            if (townCode < 0 || townCode > 9) {
                throw new IllegalArgumentException("townCode must be between 0 and 9");
            }
            this.allowedTownMask[townCode] = true;
        }
    }

    private static int toYearMonthCode(int year, int month) {
        return year * 12 + month - 1;
    }

    public String getMatricNumber() {
        return matricNumber;
    }

    public int getTargetYear() {
        return targetYear;
    }

    public String getStartMonth() {
        return startMonth;
    }

    public int getStartYearMonthCode() {
        return startYearMonthCode;
    }

    public int[] getAllowedTownCodes() {
        return allowedTownCodes.clone();
    }

    public String[] getAllowedTownNames() {
        return allowedTownNames.clone();
    }

    public boolean isTownAllowed(int townCode) {
        return townCode >= 0 && townCode < allowedTownMask.length && allowedTownMask[townCode];
    }

    @Override
    public String toString() {
        return "QueryConfig{" +
                "matricNumber='" + matricNumber + '\'' +
                ", targetYear=" + targetYear +
                ", startMonth= " + startMonth +
                ", allowedTownCodes=" + Arrays.toString(allowedTownCodes) +
                ", allowedTownNames=" + Arrays.toString(allowedTownNames) +
                '}';
    }

    private static String numberToMonth(int number) {
        return switch (number) {
            case 1 -> "January";
            case 2 -> "February";
            case 3 -> "March";
            case 4 -> "April";
            case 5 -> "May";
            case 6 -> "June";
            case 7 -> "July";
            case 8 -> "August";
            case 9 -> "September";
            case 10 -> "October";
            case 11 -> "November";
            case 12 -> "December";
            default -> throw new IllegalArgumentException("Invalid month number: " + number);
        };
    }
}