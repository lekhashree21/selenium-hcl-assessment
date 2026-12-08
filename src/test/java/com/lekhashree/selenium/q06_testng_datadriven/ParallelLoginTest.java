package com.lekhashree.selenium.q06_testng_datadriven;

import com.lekhashree.selenium.base.BaseTest;
import com.lekhashree.selenium.pages.BankLoginPage;
import com.lekhashree.selenium.utils.CsvUtil;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Q6 Task 30: same data set executed in parallel (parallel = true).
 * Safe because every thread gets its own browser through DriverFactory's ThreadLocal.
 * Run with: mvn test -DsuiteFile=testng-q06-parallel.xml
 */
public class ParallelLoginTest extends BaseTest {

    @DataProvider(name = "loginDataParallel", parallel = true)
    public Object[][] loginData() {
        return CsvUtil.read("/testdata/login_data.csv");
    }

    @Test(dataProvider = "loginDataParallel")
    public void loginInParallel(String username, String password, String expectedMessage) {
        log.info("Thread {} testing user '{}'", Thread.currentThread().getName(), username);
        String actual = new BankLoginPage(getDriver()).open(pageUrl("bank_login.html")).login(username, password);
        Assert.assertEquals(actual, expectedMessage);
    }
}
