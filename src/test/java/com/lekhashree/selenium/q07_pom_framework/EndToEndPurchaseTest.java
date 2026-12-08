package com.lekhashree.selenium.q07_pom_framework;

import com.lekhashree.selenium.base.BaseTest;
import com.lekhashree.selenium.pages.CartPage;
import com.lekhashree.selenium.pages.HomePage;
import com.lekhashree.selenium.pages.LoginPage;
import com.lekhashree.selenium.pages.OrderConfirmationPage;
import com.lekhashree.selenium.pages.PaymentPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Q7: Page Object Model. The test class only contains the business flow and assertions;
 * every locator and UI action lives in the page classes.
 */
public class EndToEndPurchaseTest extends BaseTest {

    @Test(description = "Login -> Search -> Add to Cart -> Payment -> Order Confirmation")
    public void completePurchaseFlow() {
        HomePage home = new LoginPage(driver).open(pageUrl("shop.html")).loginAs("student", "pass@123");

        home.searchFor("Mouse").addToCart("Mouse");
        home.searchFor("Keyboard").addToCart("Keyboard");
        Assert.assertEquals(home.getCartCount(), 2);

        CartPage cart = home.openCart();
        Assert.assertEquals(cart.getItemCount(), 2);
        Assert.assertEquals(cart.getTotalText(), "Total: 2200");

        PaymentPage payment = cart.checkout();
        OrderConfirmationPage confirmation = payment.payWithUpi();
        Assert.assertEquals(confirmation.getConfirmationMessage(), "Order placed successfully");
        Assert.assertTrue(confirmation.getOrderId().startsWith("ORD"));
    }

    @Test(description = "Negative: invalid login shows error")
    public void invalidLoginShowsError() {
        String error = new LoginPage(driver).open(pageUrl("shop.html")).loginExpectingError("student", "wrong");
        Assert.assertEquals(error, "Invalid username or password");
    }

    @Test(description = "Product search filters the product list")
    public void searchFiltersProducts() {
        HomePage home = new LoginPage(driver).open(pageUrl("shop.html")).loginAs("student", "pass@123");
        Assert.assertEquals(home.getProductCount(), 4);
        home.searchFor("Lap");
        Assert.assertEquals(home.getProductCount(), 1);
        home.searchFor("xyz");
        Assert.assertEquals(home.getProductCount(), 0);
    }

    @Test(description = "Negative: invalid card number is rejected on the payment page")
    public void invalidCardIsRejected() {
        HomePage home = new LoginPage(driver).open(pageUrl("shop.html")).loginAs("student", "pass@123");
        home.addToCart("Laptop");
        PaymentPage payment = home.openCart().checkout();
        Assert.assertEquals(payment.payWithCardExpectingError("1234"), "Invalid card number");
    }
}
