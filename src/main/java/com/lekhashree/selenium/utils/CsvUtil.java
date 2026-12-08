package com.lekhashree.selenium.utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Minimal CSV reader for @DataProvider data (first line is treated as header and skipped). */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static Object[][] read(String classpathResource) {
        List<Object[]> rows = new ArrayList<>();
        try (InputStream in = Objects.requireNonNull(CsvUtil.class.getResourceAsStream(classpathResource),
                "CSV not found: " + classpathResource);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }
                rows.add(line.split(",", -1)); // -1 keeps empty trailing values
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to read CSV " + classpathResource, e);
        }
        return rows.toArray(new Object[0][]);
    }
}
