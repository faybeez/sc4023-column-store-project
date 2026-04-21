package com.sc4023_group_project.query;

import java.util.Arrays;
import java.util.Objects;

public class QueryConfig {
    private final String matricNumber;
    private final int targetYear;
    private final int startMonth;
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
        this.startMonth = startMonth;
        this.startYearMonthCode = toYearMonthCode(targetYear, startMonth);
        this.allowedTownCodes = Objects.requireNonNull(allowedTownCodes, "allowedTownCodes cannot be null").clone();
        this.allowedTownNames = Objects.requireNonNull(allowedTownNames, "allowedTownNames cannot be null").clone();

        if (this.allowedTownCodes.length != this.allowedTownNames.length) {
            throw new IllegalArgumentException("allowedTownCodes and allowedTownNames must have the same length");
        }

        if (startMonth == 0) {
            startMonth = 10; // 0 is October (from project brief)
        }
        else if (startMonth < 0 || startMonth > 12) {
            throw new IllegalArgumentException("startMonth must be between 1 and 12");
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

    public int getStartMonth() {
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
                ", startMonth=" + startMonth +
                ", allowedTownCodes=" + Arrays.toString(allowedTownCodes) +
                ", allowedTownNames=" + Arrays.toString(allowedTownNames) +
                '}';
    }

    private static String numberToMonth() {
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
            case 0 -> "October";
            default -> throw new IllegalArgumentException("Invalid month number: " + number);
        };
    }
}