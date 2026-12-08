package com.lekhashree.selenium.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class CartPage extends BasePage {

    @FindBy(css = "#cartTable tbody tr")
    private List<WebElement> cartRows;

    @FindBy(id = "cartTotal")
    private WebElement cartTotal;

    @FindBy(id = "checkoutBtn")
    private WebElement checkoutButton;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public int getItemCount() {
        return cartRows.size();
    }

    public String getTotalText() {
        return getText(cartTotal);
    }

    public PaymentPage checkout() {
        click(checkoutButton);
        return new PaymentPage(driver);
    }
}
