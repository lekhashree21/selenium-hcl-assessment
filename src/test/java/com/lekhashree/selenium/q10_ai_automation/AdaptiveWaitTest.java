package com.lekhashree.selenium.q10_ai_automation;

import com.lekhashree.selenium.ai.AdaptiveWait;
import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Q10 Task 48: adaptive wait learns the typical response time of the slow banking screen. */
public class AdaptiveWaitTest extends BaseTest {

    @Test(description = "Adaptive wait records observed delays and derives the next timeout from them")
    public void adaptiveWaitLearnsFromHistory() {
        AdaptiveWait adaptiveWait = new AdaptiveWait(driver);
        String key = "account-balance";

        for (int run = 1; run <= 2; run++) {
            driver.get(pageUrl("bank.html"));
            driver.findElement(By.id("loginBtn")).click();
            WebElement balance = adaptiveWait.waitForVisible(key, By.id("accountBalance"));
            Assert.assertTrue(balance.getText().contains("Balance"));
            log.info("Run {}: learned timeout is now {} ms", run, AdaptiveWait.learnedTimeoutMs(key));
        }

        Assert.assertTrue(AdaptiveWait.getHistory(key).size() >= 2);
        Assert.assertTrue(AdaptiveWait.learnedTimeoutMs(key) >= 3000);
    }
}
