package com.lekhashree.selenium.q05_web_tables;

import com.lekhashree.selenium.base.BaseTest;
import com.lekhashree.selenium.utils.WebTableHelper;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

/** Q5: Automating Dynamic Web Tables (Tasks 21-25). */
public class WebTableTest extends BaseTest {

    private static final By TABLE = By.id("txnTable");

    @Test(description = "Task 21: row and column count are calculated dynamically")
    public void countRowsAndColumnsDynamically() {
        driver.get(pageUrl("transactions.html"));
        WebTableHelper table = new WebTableHelper(driver, TABLE);
        Assert.assertEquals(table.getColumnCount(), 5);
        int before = table.getRowCount();
        Assert.assertEquals(before, 3);

        driver.findElement(By.id("addTxnBtn")).click();                 // table grows
        Assert.assertEquals(table.getRowCount(), before + 1, "Row count must follow the table size");
    }

    @Test(description = "Tasks 22-23: XPath for row C102 and reading amount/status")
    public void readRowUsingXPath() {
        driver.get(pageUrl("transactions.html"));
        // Task 22: row containing Customer ID C102
        By rowC102 = By.xpath("//table[@id='txnTable']//tr[td[1]='C102']");
        Assert.assertTrue(driver.findElement(rowC102).isDisplayed());

        // Task 23: relative cell lookup + XPath axes (following-sibling)
        String amount = driver.findElement(By.xpath("//td[text()='C102']/following-sibling::td[3]")).getText();
        String status = driver.findElement(By.xpath("//td[text()='C102']/following-sibling::td[4]")).getText();
        Assert.assertEquals(amount, "3000");
        Assert.assertEquals(status, "Pending");
    }

    @Test(description = "Task 24: traverse all rows and columns")
    public void traverseAllRowsAndColumns() {
        driver.get(pageUrl("transactions.html"));
        WebTableHelper table = new WebTableHelper(driver, TABLE);
        List<Map<String, String>> rows = table.getAllRows();
        for (Map<String, String> row : rows) {
            log.info("Row -> {}", row);
        }
        Assert.assertEquals(rows.size(), 3);
        Assert.assertEquals(rows.get(0).get("Customer Name"), "Arun");
        Assert.assertEquals(table.getCellText(3, 4), "7500"); // 3rd row, 4th column
    }

    @Test(description = "Task 25: validate transaction status for a given customer")
    public void verifyTransactionStatus() {
        driver.get(pageUrl("transactions.html"));
        driver.findElement(By.id("addTxnBtn")).click();                 // dynamic data added at run time
        WebTableHelper table = new WebTableHelper(driver, TABLE);

        Assert.assertEquals(table.getValue("Customer ID", "C101", "Status"), "Success");
        Assert.assertEquals(table.getValue("Customer ID", "C104", "Status"), "Success");
        Assert.assertNotEquals(table.getValue("Customer ID", "C102", "Status"), "Success",
                "C102 is still pending");
        Assert.assertNull(table.getRowByKey("Customer ID", "C999"), "Unknown customer must not be found");
    }
}
