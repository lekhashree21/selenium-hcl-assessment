package com.lekhashree.selenium.q08_failure_handling;

import com.lekhashree.selenium.base.BaseTest;
import com.lekhashree.selenium.utils.SafeActions;
import com.lekhashree.selenium.utils.ScreenshotUtil;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.time.Duration;

/** Q8: working (passing) examples of the failure-handling utilities. */
public class FailureHandlingTest extends BaseTest {

    @Test(description = "Task 36: screenshot utility writes a PNG to target/screenshots")
    public void screenshotIsSavedToDisk() {
        driver.get(pageUrl("login.html"));
        String path = ScreenshotUtil.capture(driver, "manualCapture", "demo");
        Assert.assertFalse(path.isEmpty());
        Assert.assertTrue(new File(path).exists(), "Screenshot file must exist: " + path);
    }

    @Test(description = "Task 39: SafeActions retries transient failures and reports missing elements gracefully")
    public void safeActionsAreResilient() {
        driver.get(pageUrl("login.html"));
        SafeActions.clickWithRetry(driver, By.cssSelector("button[id^='login_btn_']"), 3, Duration.ofSeconds(5));
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), "Login clicked successfully");

        Assert.assertFalse(SafeActions.isPresent(driver, By.id("doesNotExist"), Duration.ofSeconds(1)));
        Assert.assertEquals(SafeActions.getTextOrDefault(driver, By.id("doesNotExist"), "N/A"), "N/A");
    }
}
