package com.lekhashree.selenium.q10_ai_automation;

import com.lekhashree.selenium.ai.SelfHealingFinder;
import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Q10 Task 46: the login button locator breaks after the UI redesign, but the test heals itself. */
public class SelfHealingTest extends BaseTest {

    @Test(description = "Locator learned on release 1.0 heals automatically on release 2.0")
    public void locatorHealsAfterUiChange() {
        SelfHealingFinder.reset();
        SelfHealingFinder finder = new SelfHealingFinder(driver);
        By loginById = By.id("loginBtn");

        // Release 1.0: locator works and the element "fingerprint" is learned
        driver.get(pageUrl("app_v1.html"));
        finder.find("login-button", loginById).click();
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), "Login clicked");

        // Release 2.0: id, class and text changed -> the old locator is broken
        driver.get(pageUrl("app_v2.html"));
        Assert.assertEquals(driver.findElements(loginById).size(), 0, "old locator must be invalid in v2");

        // same call, but the framework finds the best matching element instead of failing
        finder.find("login-button", loginById).click();
        Assert.assertEquals(driver.findElement(By.id("msg")).getText(), "Login clicked");

        Assert.assertEquals(SelfHealingFinder.getHealingEvents().size(), 1);
        log.info("Healing report: {}", SelfHealingFinder.getHealingEvents());
    }
}
