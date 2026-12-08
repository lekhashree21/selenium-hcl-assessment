package com.lekhashree.selenium.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable helper for dynamic HTML tables. The table is re-located on every call, so it
 * keeps working when rows are added/removed or the DOM is refreshed (no stale references).
 */
public class WebTableHelper {

    private final WebDriver driver;
    private final By tableLocator;

    public WebTableHelper(WebDriver driver, By tableLocator) {
        this.driver = driver;
        this.tableLocator = tableLocator;
    }

    private WebElement table() {
        return driver.findElement(tableLocator);
    }

    public int getRowCount() {
        return table().findElements(By.xpath(".//tbody/tr")).size();
    }

    public int getColumnCount() {
        return table().findElements(By.xpath(".//thead/tr/th")).size();
    }

    public List<String> getHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : table().findElements(By.xpath(".//thead/tr/th"))) {
            headers.add(th.getText().trim());
        }
        return headers;
    }

    /** 1-based row and column index. */
    public String getCellText(int row, int col) {
        return table().findElement(By.xpath(".//tbody/tr[" + row + "]/td[" + col + "]")).getText().trim();
    }

    /** Traverses every row and column and returns header -> value maps. */
    public List<Map<String, String>> getAllRows() {
        List<String> headers = getHeaders();
        List<Map<String, String>> result = new ArrayList<>();
        for (WebElement tr : table().findElements(By.xpath(".//tbody/tr"))) {
            List<WebElement> cells = tr.findElements(By.tagName("td"));
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 0; c < cells.size() && c < headers.size(); c++) {
                row.put(headers.get(c), cells.get(c).getText().trim());
            }
            result.add(row);
        }
        return result;
    }

    /** Finds the first row where column {@code keyHeader} equals {@code keyValue}; null if absent. */
    public Map<String, String> getRowByKey(String keyHeader, String keyValue) {
        for (Map<String, String> row : getAllRows()) {
            if (keyValue.equals(row.get(keyHeader))) {
                return row;
            }
        }
        return null;
    }

    public String getValue(String keyHeader, String keyValue, String targetHeader) {
        Map<String, String> row = getRowByKey(keyHeader, keyValue);
        if (row == null) {
            throw new IllegalStateException("No row found where " + keyHeader + " = " + keyValue);
        }
        return row.get(targetHeader);
    }
}
