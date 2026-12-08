package com.lekhashree.selenium.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Saves screenshots to target/screenshots/&lt;folder&gt;/&lt;testName&gt;_&lt;timestamp&gt;.png */
public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    /** @return absolute path of the saved file, or empty string if the screenshot could not be taken */
    public static String capture(WebDriver driver, String testName, String folder) {
        if (driver == null) {
            return "";
        }
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("target", "screenshots", folder);
            Files.createDirectories(dir);
            String safeName = testName.replaceAll("[^a-zA-Z0-9_.-]", "_");
            if (safeName.length() > 80) {
                safeName = safeName.substring(0, 80);
            }
            Path dest = dir.resolve(safeName + "_" + LocalDateTime.now().format(TS) + ".png");
            Files.copy(source.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toAbsolutePath().toString();
        } catch (Exception e) {
            log.warn("Could not capture screenshot for {}: {}", testName, e.getMessage());
            return "";
        }
    }
}
