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

        private static final Path EXPECTED_FILE   = Path.of("src", "test", "resources", "expected",
                        "ScanResult_U2323102A.csv");
        private static final Path GENERATED_FILE  = Path.of("ScanResult_U2323102A.csv");

        @AfterEach
        void cleanup() throws IOException {
                Files.deleteIfExists(GENERATED_FILE);
        }

        @Test
        public void normalStore_baseline_shouldMatchExpectedCsv() throws Exception {
                String simulatedInput = String.join(System.lineSeparator(),
                                "1",        // normal store
                                "n",        // don't load saved store
                                "n",        // don't save store
                                "U2323102A",
                                "2",        // run
                                "1",        // baseline
                                "3"         // exit
                ) + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_FILE));
                assertCsvEquals(EXPECTED_FILE, GENERATED_FILE);
        }

        @Test
        public void normalStore_optimized_shouldMatchExpectedCsv() throws Exception {
                String simulatedInput = String.join(System.lineSeparator(),
                                "1",        // normal store
                                "n",        // don't load saved store
                                "n",        // don't save store
                                "U2323102A",
                                "2",        // run
                                "2",        // optimized
                                "3"         // exit
                ) + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_FILE));
                assertCsvEquals(EXPECTED_FILE, GENERATED_FILE);
        }

        @Test
        public void improvedStore_baseline_shouldMatchExpectedCsv() throws Exception {
                String simulatedInput = String.join(System.lineSeparator(),
                                "2",        // improved store
                                "n",        // don't load saved store
                                "n",        // don't save store
                                "U2323102A",
                                "2",        // run
                                "1",        // baseline
                                "3"         // exit
                ) + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_FILE));
                assertCsvEquals(EXPECTED_FILE, GENERATED_FILE);
        }

        @Test
        public void improvedStore_optimized_shouldMatchExpectedCsv() throws Exception {
                String simulatedInput = String.join(System.lineSeparator(),
                                "2",        // improved store
                                "n",        // don't load saved store
                                "n",        // don't save store
                                "U2323102A",
                                "2",        // run
                                "2",        // optimized
                                "3"         // exit
                ) + System.lineSeparator();

                runAppWithInput(simulatedInput);

                assertTrue(Files.exists(GENERATED_FILE));
                assertCsvEquals(EXPECTED_FILE, GENERATED_FILE);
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
                List<String> actualLines   = Files.readAllLines(actual,   StandardCharsets.UTF_8);
                assertEquals(expectedLines, actualLines);
        }
}