package com.lekhashree.selenium.listeners;

import com.lekhashree.selenium.ai.FailureAnalyzer;
import com.lekhashree.selenium.base.DriverFactory;
import com.lekhashree.selenium.reporting.ReportWriter;
import com.lekhashree.selenium.utils.ConfigReader;
import com.lekhashree.selenium.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * ITestListener (Q8 Task 36/37): logs every test, takes a screenshot on failure
 * (and optionally on success), classifies the failure and feeds the central report.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void onTestStart(ITestResult result) {
        log.info("START  {}", testName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASS   {}", testName(result));
        record(result, "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("FAIL   {} -> {}", testName(result), result.getThrowable());
        record(result, "FAIL");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("SKIP   {}", testName(result));
        record(result, "SKIP");
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("Finished <test> '{}': passed={}, failed={}, skipped={}", context.getName(),
                context.getPassedTests().size(), context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    private void record(ITestResult result, String status) {
        String name = testName(result);
        Throwable t = result.getThrowable();
        String screenshot = "";
        if ("FAIL".equals(status)) {
            screenshot = ScreenshotUtil.capture(DriverFactory.getDriver(), name, "failed");
        } else if ("PASS".equals(status) && ConfigReader.getBoolean("screenshot.onPass", true)) {
            screenshot = ScreenshotUtil.capture(DriverFactory.getDriver(), name, "passed");
        }

        FailureAnalyzer.Analysis analysis = FailureAnalyzer.analyze(t);
        String reason = "";
        if (t != null) {
            String msg = String.valueOf(t.getMessage());
            reason = t.getClass().getSimpleName() + ": " + msg.split("\n")[0];
        }
        ReportWriter.add(new ReportWriter.ResultRow(name, browserOf(result), status, reason,
                analysis.category(), analysis.suggestion(), screenshot,
                LocalDateTime.now().format(TS), result.getEndMillis() - result.getStartMillis()));
    }

    private String testName(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            name += Arrays.toString(params);
        }
        return name;
    }

    private String browserOf(ITestResult result) {
        String fromXml = result.getTestContext().getCurrentXmlTest().getAllParameters().get("browser");
        if (fromXml != null && !fromXml.isBlank()) {
            return fromXml.toLowerCase();
        }
        String fromDriver = DriverFactory.getBrowser();
        return fromDriver != null ? fromDriver : ConfigReader.get("browser", "chrome");
    }
}
