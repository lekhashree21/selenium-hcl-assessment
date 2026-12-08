package com.lekhashree.selenium.ai;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Intelligent (adaptive) wait (Q10 Task 48).
 * - waits for document.readyState == complete first
 * - polls with exponential back-off (100ms -> 1s) instead of a fixed interval
 * - LEARNS how long each named element normally takes and derives the next timeout from it
 *   (1.5 x slowest observed, clamped), so fast screens fail fast and slow screens do not flake.
 */
public class AdaptiveWait {

    private static final Logger log = LogManager.getLogger(AdaptiveWait.class);
    private static final Map<String, List<Long>> HISTORY = new ConcurrentHashMap<>();
    private static final long DEFAULT_TIMEOUT_MS = 20_000;
    private static final long MIN_TIMEOUT_MS = 3_000;
    private static final long MAX_TIMEOUT_MS = 45_000;

    private final WebDriver driver;

    public AdaptiveWait(WebDriver driver) {
        this.driver = driver;
    }
private static final int MIN_SAMPLES = 3;

public static long learnedTimeoutMs(String key) {
    List<Long> observed = HISTORY.get(key);
    if (observed == null || observed.size() < MIN_SAMPLES) {
        return DEFAULT_TIMEOUT_MS;   // not enough evidence yet - stay safe
    }
    long slowest = Collections.max(observed);
    long learned = Math.max((long) (slowest * 1.5), slowest + 5_000); // safety margin for variable delays
    return Math.max(MIN_TIMEOUT_MS, Math.min(MAX_TIMEOUT_MS, learned));
}

    public static List<Long> getHistory(String key) {
        return new ArrayList<>(HISTORY.getOrDefault(key, List.of()));
    }

    public WebElement waitForVisible(String key, By locator) {
        waitForDomReady();
        long timeout = learnedTimeoutMs(key);
        long start = System.currentTimeMillis();
        long poll = 100;
        log.info("AdaptiveWait '{}' using timeout {} ms", key, timeout);

        while (System.currentTimeMillis() - start < timeout) {
            try {
                WebElement el = driver.findElement(locator);
                if (el.isDisplayed()) {
                    long took = System.currentTimeMillis() - start;
                    HISTORY.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(took);
                    log.info("AdaptiveWait '{}' satisfied after {} ms", key, took);
                    return el;
                }
            } catch (NoSuchElementException | StaleElementReferenceException ignored) {
                // keep polling
            }
            try {
                Thread.sleep(poll);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
            poll = Math.min(poll * 2, 1000);
        }
        throw new TimeoutException("AdaptiveWait '" + key + "' timed out after " + timeout + " ms for " + locator);
    }

    private void waitForDomReady() {
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}
