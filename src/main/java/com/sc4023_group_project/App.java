package com.sc4023_group_project;

import com.sc4023_group_project.storage.ColumnStore;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
public class App 
{
    public static void main( String[] args ) throws IOException {
        Path csvPath = Paths.get("data", "ResalePricesSingapore.csv");

        ColumnStore store = ColumnStore.load(csvPath);

        System.out.println("ColumnStore created successfully.");
        System.out.println("Total records: " + store.size());
    }
}
