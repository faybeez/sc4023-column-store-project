package com.sc4023_group_project.storage;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public interface IColumnStore {
    int size();

    void save(Path path) throws Exception;

default void writeIntColumn(Path path, int[] values) throws IOException {
    try (java.io.BufferedWriter writer = Files.newBufferedWriter(path)) {
        for (int v : values) {
            writer.write(Integer.toString(v));
            writer.newLine();
        }
    }
}

default void writeDoubleColumn(Path path, double[] values) throws IOException {
    try (java.io.BufferedWriter writer = Files.newBufferedWriter(path)) {
        for (double v : values) {
            writer.write(Double.toString(v));
            writer.newLine();
        }
    }
}

default void writeShortColumn(Path path, short[] values) throws IOException {
    try (java.io.BufferedWriter writer = Files.newBufferedWriter(path)) {
        for (short v : values) {
            writer.write(Short.toString(v));
            writer.newLine();
        }
    }
}

default void writeStringColumn(Path path, String[] values) throws IOException {
    try (java.io.BufferedWriter writer = Files.newBufferedWriter(path)) {
        for (String v : values) {
            writer.write(v == null ? "" : v);
            writer.newLine();
        }
    }
}

default void writeMapping(Path path, Map<String, Integer> mapping) throws IOException {
    try (java.io.BufferedWriter writer = Files.newBufferedWriter(path)) {
        for (Map.Entry<String, Integer> entry : mapping.entrySet()) {
            writer.write(entry.getKey() + "," + entry.getValue());
            writer.newLine();
        }
    }
}

static int[] readIntColumn(Path path) throws IOException {
    java.util.List<String> lines = Files.readAllLines(path);
    int[] values = new int[lines.size()];

    for (int i = 0; i < lines.size(); i++) {
        values[i] = Integer.parseInt(lines.get(i).trim());
    }

    return values;
}

static double[] readDoubleColumn(Path path) throws IOException {
    java.util.List<String> lines = Files.readAllLines(path);
    double[] values = new double[lines.size()];

    for (int i = 0; i < lines.size(); i++) {
        values[i] = Double.parseDouble(lines.get(i).trim());
    }

    return values;
}

static short[] readShortColumn(Path path) throws IOException {
    java.util.List<String> lines = Files.readAllLines(path);
    short[] values = new short[lines.size()];

    for (int i = 0; i < lines.size(); i++) {
        values[i] = Short.parseShort(lines.get(i).trim());
    }

    return values;
}

static String[] readStringColumn(Path path) throws IOException {
    java.util.List<String> lines = Files.readAllLines(path);
    String[] values = new String[lines.size()];

    for (int i = 0; i < lines.size(); i++) {
        values[i] = lines.get(i);
    }

    return values;
}

static Map<String, Integer> readMapping(Path path) throws IOException {
    Map<String, Integer> mapping = new HashMap<>();
    try (java.io.BufferedReader reader = Files.newBufferedReader(path)) {
        String line;
        while ((line = reader.readLine()) != null) {
            int commaIdx = line.lastIndexOf(',');  // split on LAST comma to be safe
            String key = line.substring(0, commaIdx);
            int code   = Integer.parseInt(line.substring(commaIdx + 1));
            mapping.put(key, code);
        }
    }
    return mapping;
}

static Map<Integer, String> reverseOf(Map<String, Integer> mapping) {
    Map<Integer, String> reverse = new HashMap<>();
    mapping.forEach((k, v) -> reverse.put(v, k));
    return reverse;
}


    static Path toColumnStorePath(Path csvPath, String dateText, String columnName) {
    String fileName = csvPath.getFileName().toString();
    int dotIndex = fileName.lastIndexOf('.');
    String baseName = (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);

    String storeFileName = baseName + "_" + dateText + "_" + columnName + ".store";

    Path parent = csvPath.getParent();
    return (parent == null) ? Path.of(storeFileName) : parent.resolve(storeFileName);
}
}