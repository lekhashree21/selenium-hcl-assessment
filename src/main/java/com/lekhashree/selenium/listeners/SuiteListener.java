package com.lekhashree.selenium.listeners;

import com.lekhashree.selenium.reporting.ReportWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/** ISuiteListener (Q8 Task 37): runs once per suite - clears state at start, writes reports at the end. */
public class SuiteListener implements ISuiteListener {

    private static final Logger log = LogManager.getLogger(SuiteListener.class);

    @Override
    public void onStart(ISuite suite) {
        ReportWriter.clear();
        log.info("===== SUITE STARTED: {} =====", suite.getName());
    }

    @Override
    public void onFinish(ISuite suite) {
        ReportWriter.writeAll();
        log.info("===== SUITE FINISHED: {} (reports in target/reports) =====", suite.getName());
    }
}
