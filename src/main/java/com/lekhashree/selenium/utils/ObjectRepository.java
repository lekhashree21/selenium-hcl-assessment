package com.lekhashree.selenium.utils;

import org.openqa.selenium.By;

import java.io.InputStream;
import java.util.Properties;

/**
 * Object Repository: locators kept outside Java code in objectrepository/locators.properties.
 * Format:  key=strategy=value   e.g.  order.id=id=orderId
 */
public final class ObjectRepository {

    private static final Properties LOCATORS = new Properties();

    static {
        try (InputStream in = ObjectRepository.class.getResourceAsStream("/objectrepository/locators.properties")) {
            if (in != null) {
                LOCATORS.load(in);
            }
        } catch (Exception e) {
            throw new RuntimeException("Cannot load object repository", e);
        }
    }

    private ObjectRepository() {
    }

    public static By get(String key) {
        String entry = LOCATORS.getProperty(key);
        if (entry == null) {
            throw new IllegalArgumentException("Locator key not found in object repository: " + key);
        }
        int idx = entry.indexOf('=');
        String strategy = entry.substring(0, idx).trim().toLowerCase();
        String value = entry.substring(idx + 1).trim();
        switch (strategy) {
            case "id":
                return By.id(value);
            case "name":
                return By.name(value);
            case "css":
                return By.cssSelector(value);
            case "xpath":
                return By.xpath(value);
            default:
                throw new IllegalArgumentException("Unsupported locator strategy: " + strategy);
        }
    }
}
