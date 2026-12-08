package com.lekhashree.selenium.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Exception-handling wrappers that make actions resilient to common transient failures. */
public final class SafeActions {

    private static final Logger log = LogManager.getLogger(SafeActions.class);

    private SafeActions() {
    }

    /** Re-finds and clicks the element again when it goes stale or is briefly covered by an overlay. */
    public static void clickWithRetry(WebDriver driver, By locator, int maxAttempts, Duration waitPerAttempt) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                new WebDriverWait(driver, waitPerAttempt)
                        .until(ExpectedConditions.elementToBeClickable(locator))
                        .click();
                return;
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                log.warn("Click attempt {}/{} failed on {} -> {}", attempt, maxAttempts, locator,
                        e.getClass().getSimpleName());
                if (attempt == maxAttempts) {
                    throw e;
                }
            }
        }
    }

    public static boolean isPresent(WebDriver driver, By locator, Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public static String getTextOrDefault(WebDriver driver, By locator, String defaultValue) {
        try {
            WebElement el = driver.findElement(locator);
            return el.getText();
        } catch (Exception e) {
            log.warn("Could not read text of {} -> {}", locator, e.getClass().getSimpleName());
            return defaultValue;
        }
    }
}
