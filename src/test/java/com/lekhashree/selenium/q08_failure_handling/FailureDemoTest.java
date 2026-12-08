package com.lekhashree.selenium.q08_failure_handling;

import com.lekhashree.selenium.base.BaseTest;
import com.lekhashree.selenium.listeners.RetryAnalyzer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * INTENTIONALLY FAILING tests used to demonstrate screenshots, logging and the failure report.
 * They are NOT part of the default suite. Run them with:
 *   mvn test -DsuiteFile=testng-q08-failure-demo.xml
 * then open target/reports/chrome/execution-report.html and target/screenshots/failed/
 */
public class FailureDemoTest extends BaseTest {

    @Test(retryAnalyzer = RetryAnalyzer.class, description = "Element not found -> TimeoutException (retried once)")
    public void elementNotFoundDemo() {
        driver.get(pageUrl("login.html"));
        new WebDriverWait(driver, Duration.ofSeconds(2))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("nonExistingElement")));
    }

    @Test(description = "Incorrect expected result -> AssertionError")
    public void wrongExpectedResultDemo() {
        driver.get(pageUrl("login.html"));
        driver.findElement(By.cssSelector("button[id^='login_btn_']")).click();
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), "Welcome back!");
    }

    @Test(description = "Application server error simulation")
    public void serverErrorDemo() {
        driver.get(pageUrl("login.html"));
        throw new IllegalStateException("HTTP 503 Service Unavailable while calling /api/login");
    }
}
