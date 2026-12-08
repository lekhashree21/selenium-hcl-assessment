package com.lekhashree.selenium.listeners;

import com.lekhashree.selenium.utils.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test up to retry.count times (use only for flaky, environment-related failures). */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int max = ConfigReader.getInt("retry.count", 1);
        if (attempt < max) {
            attempt++;
            return true;
        }
        return false;
    }
}
