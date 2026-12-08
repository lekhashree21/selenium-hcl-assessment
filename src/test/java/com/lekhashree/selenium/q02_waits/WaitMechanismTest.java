package com.lekhashree.selenium.q02_waits;

import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/** Q2: Handling Synchronization Issues Using Wait Mechanisms (Tasks 6-10). */
public class WaitMechanismTest extends BaseTest {

    private final By balance = By.id("accountBalance");

    private void doLogin() {
        driver.get(pageUrl("bank.html"));
        driver.findElement(By.id("username")).sendKeys("CUST1001");
        driver.findElement(By.id("password")).sendKeys("secret@123");
        driver.findElement(By.id("loginBtn")).click();
    }

    @Test(description = "Task 6: root cause - element read before it exists in the DOM")
    public void withoutWaitFails() {
        doLogin();
        Assert.assertThrows(NoSuchElementException.class, () -> driver.findElement(balance));
    }

    @Test(description = "Task 7: Implicit wait")
    public void implicitWait() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        doLogin();
        Assert.assertTrue(driver.findElement(balance).getText().contains("Balance"));
        driver.manage().timeouts().implicitlyWait(Duration.ZERO); // never mix implicit with explicit waits
    }

    @Test(description = "Task 7/8/9: Explicit wait - recommended solution (WebDriverWait + ExpectedConditions)")
    public void explicitWait() {
        doLogin();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(balance));
        Assert.assertTrue(element.getText().contains("Balance"));
    }

    @Test(description = "Task 7: Fluent wait - custom polling and ignored exceptions")
    public void fluentWait() {
        doLogin();
        FluentWait<WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(15))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .withMessage("Account balance did not appear within 15 seconds");
        WebElement element = wait.until(d -> {
            WebElement e = d.findElement(balance);
            return e.isDisplayed() ? e : null;
        });
        Assert.assertTrue(element.getText().contains("Balance"));
    }
}
