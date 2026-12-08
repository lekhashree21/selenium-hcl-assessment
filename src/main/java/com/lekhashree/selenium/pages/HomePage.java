package com.lekhashree.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/** Product Search module. */
public class HomePage extends BasePage {

    @FindBy(id = "searchBox")
    private WebElement searchBox;

    @FindBy(id = "searchBtn")
    private WebElement searchButton;

    @FindBy(css = ".product-card")
    private List<WebElement> productCards;

    @FindBy(id = "cartCount")
    private WebElement cartCount;

    @FindBy(id = "cartBtn")
    private WebElement cartButton;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage searchFor(String text) {
        type(searchBox, text);
        click(searchButton);
        return this;
    }

    public int getProductCount() {
        return productCards.size();
    }

    /** Add to Cart module: product button is located dynamically from the product name. */
    public HomePage addToCart(String productName) {
        By addButton = By.xpath("//div[@class='product-card'][@data-name='" + productName
                + "']//button[contains(@class,'add-to-cart')]");
        wait.until(d -> !d.findElements(addButton).isEmpty());
        driver.findElement(addButton).click();
        return this;
    }

    public int getCartCount() {
        return Integer.parseInt(getText(cartCount));
    }

    public CartPage openCart() {
        click(cartButton);
        return new CartPage(driver);
    }
}
