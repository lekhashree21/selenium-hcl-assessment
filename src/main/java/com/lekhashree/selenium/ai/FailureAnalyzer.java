package com.lekhashree.selenium.ai;

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * AI-assisted failure analysis (Q10 Task 49).
 * Layer 1 (here): fast rule-based triage that classifies every failure and suggests an action.
 * Layer 2 (optional): buildLlmPrompt() packages test name + stack trace + logs so an LLM can
 * produce a deeper root-cause summary; screenshots can be attached as images to the same request.
 */
public final class FailureAnalyzer {

    public record Analysis(String category, String suggestion) {
    }

    private FailureAnalyzer() {
    }

    public static Analysis analyze(Throwable t) {
        if (t == null) {
            return new Analysis("-", "-");
        }
        String msg = String.valueOf(t.getMessage()).toLowerCase();

        if (msg.contains("503") || msg.contains("502") || msg.contains("500")
                || msg.contains("internal server error") || msg.contains("service unavailable")) {
            return new Analysis("SERVER_ERROR",
                    "Application/server returned an error. Check backend logs and environment health; not a script defect.");
        }
        if (t instanceof NoSuchElementException) {
            return new Analysis("LOCATOR_ISSUE",
                    "Element not in DOM. UI may have changed - update locator or enable self-healing / add a wait.");
        }
        if (t instanceof TimeoutException) {
            return new Analysis("SYNCHRONIZATION",
                    "Condition not met in time. Verify locator, page load, and increase/adapt the explicit wait.");
        }
        if (t instanceof StaleElementReferenceException) {
            return new Analysis("STALE_ELEMENT",
                    "DOM refreshed after the element was found. Re-locate the element before use (SafeActions).");
        }
        if (t instanceof ElementClickInterceptedException) {
            return new Analysis("UI_OVERLAY",
                    "Another element covers the target. Wait for overlay/loader to disappear or scroll into view.");
        }
        if (t instanceof AssertionError) {
            return new Analysis("FUNCTIONAL_DEFECT",
                    "Actual result differs from expected. Compare screenshot and test data; possible application bug.");
        }
        if (t instanceof WebDriverException && (msg.contains("session") || msg.contains("unreachable")
                || msg.contains("disconnected"))) {
            return new Analysis("BROWSER_ENVIRONMENT",
                    "Browser/driver session problem. Check driver-browser version match and machine resources.");
        }
        return new Analysis("UNKNOWN", "Manual analysis required. Review stack trace and logs.");
    }

    /** Prompt for an LLM-based root-cause analysis (send together with the screenshot). */
    public static String buildLlmPrompt(String testName, Throwable t, String recentLogs) {
        StringWriter sw = new StringWriter();
        if (t != null) {
            t.printStackTrace(new PrintWriter(sw));
        }
        String stack = sw.toString();
        if (stack.length() > 3000) {
            stack = stack.substring(0, 3000);
        }
        return "You are a senior test automation engineer.\n"
                + "Test: " + testName + "\n"
                + "Stack trace:\n" + stack + "\n"
                + "Recent logs:\n" + recentLogs + "\n"
                + "Tasks: 1) classify the failure as LOCATOR_ISSUE, SYNCHRONIZATION, FUNCTIONAL_DEFECT, "
                + "ENVIRONMENT or TEST_DATA; 2) give the most likely root cause; 3) suggest a fix; "
                + "4) give a confidence score 0-100. Answer in JSON.";
    }
}
