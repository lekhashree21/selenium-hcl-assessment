package com.lekhashree.selenium.q01_locators;

import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Q1: Dynamic Web Element Identification and Locator Strategy (Tasks 1-5).
 * The Login button ID changes on every refresh (login_btn_123, login_btn_456 ...).
 */
public class DynamicLocatorTest extends BaseTest {

    private static final String SUCCESS = "Login clicked successfully";

    @Test(description = "Task 1: fixed ID locator breaks because the ID is regenerated")
    public void fixedIdLocatorFails() {
        driver.get(pageUrl("login.html"));
        Assert.assertThrows(NoSuchElementException.class, () -> driver.findElement(By.id("login_btn_000")));
    }

    @Test(description = "Task 2: dynamic XPath using starts-with()")
    public void dynamicXPath() {
        driver.get(pageUrl("login.html"));
        driver.findElement(By.xpath("//button[starts-with(@id,'login_btn_')]")).click();
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), SUCCESS);
    }

    @Test(description = "Task 2: dynamic CSS selector using attribute prefix ^=")
    public void dynamicCssSelector() {
        driver.get(pageUrl("login.html"));
        driver.findElement(By.cssSelector("button[id^='login_btn_']")).click();
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), SUCCESS);
    }

    @Test(description = "Task 4: stable locators that do not depend on the dynamic ID")
    public void stableLocatorStrategy() {
        driver.get(pageUrl("login.html"));
        driver.findElement(By.cssSelector("[data-testid='login-submit']"));          // best: test attribute
        driver.findElement(By.xpath("//button[normalize-space()='Login']"));          // visible text
        driver.findElement(By.xpath("//button[contains(@id,'login_btn')]"));          // partial id
        driver.findElement(By.cssSelector("[data-testid='login-submit']")).click();
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), SUCCESS);
    }

    @Test(description = "Task 5: locate and click Login across three refreshes")
    public void locatorSurvivesRefresh() {
        By loginBtn = By.xpath("//button[starts-with(@id,'login_btn_')]");
        for (int i = 1; i <= 3; i++) {
            driver.get(pageUrl("login.html"));
            driver.navigate().refresh();
            WebElement btn = driver.findElement(loginBtn);
            log.info("Execution {} -> button id = {}", i, btn.getDomAttribute("id"));
            btn.click();
            Assert.assertEquals(driver.findElement(By.id("msg")).getText(), SUCCESS);
        }
    }
}
