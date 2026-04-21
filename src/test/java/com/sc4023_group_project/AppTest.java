package com.sc4023_group_project;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.Test;
import org.junit.jupiter.api.AfterEach;

public class AppTest {

        private static final Path GENERATED_BASELINE = Path.of("src", "test", "resources", "expected",
                        "ScanResult_U2323102A_baseline.csv");

        private static final Path GENERATED_OPTIMIZED = Path.of("src", "test", "resources", "expected",
                        "ScanResult_U2323102A_optimized.csv");
        private static final Path GENERATED_PATH_BASELINE = Path.of("ScanResult_U2323102A_baseline.csv");
        private static final Path GENERATED_PATH_OPTIMIZED = Path.of("ScanResult_U2323102A_optimized.csv");

        @AfterEach
        void cleanup() throws IOException {
                Files.deleteIfExists(GENERATED_PATH_BASELINE);
                Files.deleteIfExists(GENERATED_PATH_OPTIMIZED);
        }

        @Test
        public void normalStore_baseline_shouldMatchExpectedCsv() throws Exception {
                Path expectedFile = Path.of("ScanResult_U2323102A_baseline.csv");

                String simulatedInput = String.join(System.lineSeparator(),
                                "1",
                                "U2323102A",
                                "2",
                                "1",
                                "3") + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_BASELINE));

                assertCsvEquals(expectedFile, GENERATED_BASELINE);
        }

        @Test
        public void normalStore_optimized_shouldMatchExpectedCsv() throws Exception {
                Path expectedFile = Path.of("ScanResult_U2323102A_optimized.csv");

                String simulatedInput = String.join(System.lineSeparator(),
                                "1",
                                "U2323102A",
                                "2",
                                "2",
                                "3") + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_OPTIMIZED));

                assertCsvEquals(expectedFile, GENERATED_OPTIMIZED);
        }

        @Test
        public void improvedStore_baseline_shouldMatchExpectedCsv() throws Exception {
                Path expectedFile = Path.of("ScanResult_U2323102A_baseline.csv");

                String simulatedInput = String.join(System.lineSeparator(),
                                "2",
                                "U2323102A",
                                "2",
                                "1",
                                "3") + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_BASELINE));

                assertCsvEquals(expectedFile, GENERATED_BASELINE);
        }

        @Test
        public void improvedStore_optimized_shouldMatchExpectedCsv() throws Exception {
                Path expectedFile = Path.of("ScanResult_U2323102A_optimized.csv");

                String simulatedInput = String.join(System.lineSeparator(),
                                "2",
                                "U2323102A",
                                "2",
                                "2",
                                "3") + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_OPTIMIZED));

                assertCsvEquals(expectedFile, GENERATED_OPTIMIZED);
        }

        private void runAppWithInput(String simulatedInput) throws Exception {
                InputStream originalIn = System.in;

                try {
                        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));
                        App.main(new String[0]);
                } finally {
                        System.setIn(originalIn);
                }
        }

        private void assertCsvEquals(Path expected, Path actual) throws IOException {
                List<String> expectedLines = Files.readAllLines(expected, StandardCharsets.UTF_8);
                List<String> actualLines = Files.readAllLines(actual, StandardCharsets.UTF_8);

                assertEquals(expectedLines, actualLines);
        }
}