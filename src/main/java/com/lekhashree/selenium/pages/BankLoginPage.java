package com.lekhashree.selenium.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/** Page object for bank_login.html (Q6 data-driven login). */
public class BankLoginPage extends BasePage {

    @FindBy(id = "username")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "loginBtn")
    private WebElement loginButton;

    @FindBy(id = "message")
    private WebElement message;

    public BankLoginPage(WebDriver driver) {
        super(driver);
    }

    public BankLoginPage open(String url) {
        driver.get(url);
        return this;
    }

    /** Performs login and returns the message shown by the application. */
    public String login(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return waitForNonEmptyText(message);
    }
}
