package com.lekhashree.selenium.base;

import com.lekhashree.selenium.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.time.Duration;
import java.util.Objects;

/**
 * Common setup / teardown for every UI test.
 * Browser comes from the TestNG XML parameter "browser", else -Dbrowser, else config.properties.
 * Run headless:  mvn test -Dheadless=true
 * Note: for parallel tests use getDriver() (ThreadLocal) instead of the shared "driver" field.
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    protected WebDriver driver;

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browserParam) {
        String browser = browserParam.isBlank() ? ConfigReader.get("browser", "chrome") : browserParam;
        try {
            driver = DriverFactory.initDriver(browser, ConfigReader.getBoolean("headless", false));
        } catch (WebDriverException e) {
            throw new SkipException("Cannot start browser '" + browser + "': " + e.getMessage());
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        log.info("Started {} browser", browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
        driver = null;
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /** Returns file:// URL of an HTML page kept in src/test/resources/testapp */
    protected String pageUrl(String fileName) {
        return Objects.requireNonNull(
                BaseTest.class.getResource("/testapp/" + fileName),
                "Test page not found: " + fileName).toExternalForm();
    }
}
