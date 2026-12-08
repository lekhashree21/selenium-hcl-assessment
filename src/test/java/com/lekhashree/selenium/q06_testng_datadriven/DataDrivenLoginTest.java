package com.lekhashree.selenium.q06_testng_datadriven;

import com.lekhashree.selenium.base.BaseTest;
import com.lekhashree.selenium.pages.BankLoginPage;
import com.lekhashree.selenium.utils.CsvUtil;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Q6 Tasks 26-27: one test method + @DataProvider replaces 100 separate scripts. */
public class DataDrivenLoginTest extends BaseTest {

    /** Data comes from src/test/resources/testdata/login_data.csv - add rows, not code. */
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return CsvUtil.read("/testdata/login_data.csv");
    }

    @Test(dataProvider = "loginData", description = "Login with many username/password combinations")
    public void validateLoginWithMultipleDatasets(String username, String password, String expectedMessage) {
        String actual = new BankLoginPage(getDriver()).open(pageUrl("bank_login.html")).login(username, password);
        Assert.assertEquals(actual, expectedMessage,
                "Unexpected message for user='" + username + "'");
    }
}
