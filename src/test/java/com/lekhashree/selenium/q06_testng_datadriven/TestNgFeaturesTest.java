package com.lekhashree.selenium.q06_testng_datadriven;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

/** Q6 Tasks 28-29: lifecycle annotations, priority, dependsOnMethods, invocationCount (no browser needed). */
public class TestNgFeaturesTest {

    private static final Logger log = LogManager.getLogger(TestNgFeaturesTest.class);
    private static final AtomicInteger REFRESH_COUNT = new AtomicInteger();

    @BeforeMethod
    public void beforeEachTest(Method method) {
        log.info("@BeforeMethod -> preparing for {}", method.getName());
    }

    @AfterMethod
    public void afterEachTest(Method method) {
        log.info("@AfterMethod  -> cleaning up after {}", method.getName());
    }

    @Test(priority = 1)
    public void launchApplication() {
        Assert.assertTrue(true, "application launched");
    }

    @Test(priority = 2, dependsOnMethods = "launchApplication")
    public void login() {
        Assert.assertTrue(true, "login done - runs only if launchApplication passed");
    }

    @Test(priority = 3, dependsOnMethods = "login")
    public void searchProduct() {
        Assert.assertTrue(true, "search done - skipped automatically if login fails");
    }

    @Test(priority = 4, invocationCount = 3)
    public void refreshPageRepeatedly() {
        log.info("Refresh run #{}", REFRESH_COUNT.incrementAndGet());
    }

    @Test(priority = 5, dependsOnMethods = "refreshPageRepeatedly")
    public void verifyInvocationCount() {
        Assert.assertEquals(REFRESH_COUNT.get(), 3);
    }

    @Test(priority = 6, timeOut = 3000)
    public void mustFinishWithinThreeSeconds() throws InterruptedException {
        Thread.sleep(200);
    }

    @Test(enabled = false, description = "Disabled tests are ignored by TestNG")
    public void featureUnderDevelopment() {
        Assert.fail("never executed");
    }
}
