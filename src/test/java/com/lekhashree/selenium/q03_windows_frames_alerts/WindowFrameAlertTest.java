package com.lekhashree.selenium.q03_windows_frames_alerts;

import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/** Q3: Multiple Windows, Frames and JavaScript Alerts (Tasks 11-15). */
public class WindowFrameAlertTest extends BaseTest {

    private WebDriverWait wait;
    private String parentWindow;

    /** Logs in, opens the Policy Details window and switches to it (Task 11). */
    private void openPolicyWindow() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // user logs in and clicks Policy Details
        driver.get(pageUrl("insurance.html"));
        driver.findElement(By.id("username")).sendKeys("customer1");
        driver.findElement(By.id("password")).sendKeys("secret");
        driver.findElement(By.id("loginBtn")).click();

        // Task 11: remember parent, click, wait for the 2nd window and switch to it
        parentWindow = driver.getWindowHandle();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("policyDetailsBtn"))).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(parentWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }
    }

    @Test(description = "Tasks 11-15: window + frame + confirm alert (accept)")
    public void handleWindowFrameAndAlert() {
        openPolicyWindow();
        Assert.assertEquals(driver.findElement(By.id("policyNo")).getText(), "Policy No: POL-2026-001");

        // Tasks 12-13: switch to the iframe, read customer data, return to the main content
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("customerFrame")));
        Assert.assertEquals(driver.findElement(By.id("custName")).getText(), "Arun Kumar");
        Assert.assertEquals(driver.findElement(By.id("custPhone")).getText(), "9876543210");
        driver.switchTo().defaultContent();

        // Task 14: JavaScript confirmation alert
        driver.findElement(By.id("deletePolicyBtn")).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Are you sure you want to delete this policy?");
        alert.accept();
        Assert.assertEquals(driver.findElement(By.id("status")).getText(), "Policy deleted successfully");

        driver.close();                          // close child window
        driver.switchTo().window(parentWindow);  // back to parent
        Assert.assertTrue(driver.findElement(By.id("policyDetailsBtn")).isDisplayed());
    }

    @Test(description = "Task 14: dismiss the confirmation alert -> policy is NOT deleted")
    public void dismissAlertCancelsDeletion() {
        openPolicyWindow();
        driver.findElement(By.id("deletePolicyBtn")).click();
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
        Assert.assertEquals(driver.findElement(By.id("status")).getText(), "Deletion cancelled");
    }
}
