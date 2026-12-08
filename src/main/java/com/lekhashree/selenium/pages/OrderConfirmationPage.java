package com.lekhashree.selenium.pages;

import com.lekhashree.selenium.utils.ObjectRepository;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Order Confirmation module - locators come from the Object Repository (locators.properties). */
public class OrderConfirmationPage extends BasePage {

    public OrderConfirmationPage(WebDriver driver) {
        super(driver);
    }

    public String getConfirmationMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ObjectRepository.get("order.message")))
                .getText().trim();
    }

    public String getOrderId() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ObjectRepository.get("order.id")))
                .getText().trim();
    }
}
