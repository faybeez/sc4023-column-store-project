package com.sc4023_group_project.query;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public final class MatricQueryParser {
    private static final String[] DIGIT_TO_TOWN = {
            "BEDOK",
            "BUKIT PANJANG",
            "CLEMENTI",
            "CHOA CHU KANG",
            "HOUGANG",
            "JURONG WEST",
            "PASIR RIS",
            "TAMPINES",
            "WOODLANDS",
            "YISHUN"
    };

    private MatricQueryParser() {
    }

    public static QueryConfig parse(String matricNumber) {
        if (matricNumber == null || matricNumber.isBlank()) {
            throw new IllegalArgumentException("Matric number cannot be null or blank");
        }

        List<Integer> digits = extractDigits(matricNumber);
        if (digits.size() < 2) {
            throw new IllegalArgumentException("Matric number must contain at least 2 digits");
        }

        int secondLastDigit = digits.get(digits.size() - 2);
        int lastDigit = digits.get(digits.size() - 1);

        int startMonth = toStartMonth(secondLastDigit);
        int targetYear = toTargetYear(lastDigit);

        TreeSet<Integer> uniqueDigits = new TreeSet<>(digits);

        int[] allowedTownCodes = new int[uniqueDigits.size()];
        String[] allowedTownNames = new String[uniqueDigits.size()];

        int index = 0;
        for (int digit : uniqueDigits) {
            allowedTownCodes[index] = digit;
            allowedTownNames[index] = DIGIT_TO_TOWN[digit];
            index++;
        }

        return new QueryConfig(
                matricNumber,
                targetYear,
                startMonth,
                allowedTownCodes,
                allowedTownNames
        );
    }

    private static List<Integer> extractDigits(String matricNumber) {
        List<Integer> digits = new ArrayList<>();

        for (char c : matricNumber.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.add(Character.digit(c, 10));
            }
        }

        return digits;
    }

    private static int toStartMonth(int digit) {
        if (digit == 0) {
            return 10;
        }
        return digit;
    }

    private static int toTargetYear(int digit) {
        if (digit >= 5) {
            return 2010 + digit; // 5->2015, 6->2016, ..., 9->2019
        }
        return 2020 + digit;     // 0->2020, 1->2021, ..., 4->2024
    }
}