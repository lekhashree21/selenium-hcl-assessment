package com.lekhashree.selenium.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class PaymentPage extends BasePage {

    @FindBy(id = "paymentMode")
    private WebElement paymentMode;

    @FindBy(id = "cardNumber")
    private WebElement cardNumber;

    @FindBy(id = "payBtn")
    private WebElement payButton;

    @FindBy(id = "paymentError")
    private WebElement paymentError;

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public OrderConfirmationPage payWithUpi() {
        new Select(wait.until(ExpectedConditions.visibilityOf(paymentMode))).selectByVisibleText("UPI");
        click(payButton);
        return new OrderConfirmationPage(driver);
    }

    public String payWithCardExpectingError(String card) {
        new Select(wait.until(ExpectedConditions.visibilityOf(paymentMode))).selectByVisibleText("Card");
        type(cardNumber, card);
        click(payButton);
        return waitForNonEmptyText(paymentError);
    }
}
