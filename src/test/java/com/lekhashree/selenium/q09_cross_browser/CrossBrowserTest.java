package com.lekhashree.selenium.q09_cross_browser;

import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Q9: identical tests executed on Chrome, Firefox and Edge.
 * The browser comes from the TestNG XML parameter (see testng-crossbrowser.xml); BaseTest creates it.
 */
public class CrossBrowserTest extends BaseTest {

    @Test(description = "Page loads with the expected title on every browser")
    public void pageTitleIsSame() {
        driver.get(pageUrl("employee.html"));
        log.info("Running on {}", ((HasCapabilities) driver).getCapabilities().getBrowserName());
        Assert.assertEquals(driver.getTitle(), "Employee Management");
    }

    @Test(description = "Add an employee - works identically across browsers")
    public void addEmployeeAppearsInTable() {
        driver.get(pageUrl("employee.html"));
        driver.findElement(By.id("empName")).sendKeys("Lekhashree");
        new Select(driver.findElement(By.id("empDept"))).selectByVisibleText("IT");

        // Browser-specific pitfall: typing into <input type="date"> depends on the browser's locale/format.
        // A reliable cross-browser approach is to set the ISO value (yyyy-MM-dd) through JavaScript.
        WebElement date = driver.findElement(By.id("empDate"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", date, "2026-08-15");

        driver.findElement(By.id("addEmpBtn")).click();

        String row = driver.findElement(By.cssSelector("#empTable tbody tr")).getText();
        Assert.assertTrue(row.contains("Lekhashree"), row);
        Assert.assertTrue(row.contains("IT"), row);
        Assert.assertTrue(row.contains("2026-08-15"), row);
    }
}
