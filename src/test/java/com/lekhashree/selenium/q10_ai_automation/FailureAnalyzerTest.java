package com.lekhashree.selenium.q10_ai_automation;

import com.lekhashree.selenium.ai.FailureAnalyzer;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Q10 Task 49: failure triage classification (pure logic, no browser required). */
public class FailureAnalyzerTest {

    @Test
    public void classifiesCommonFailures() {
        Assert.assertEquals(FailureAnalyzer.analyze(new NoSuchElementException("no such element")).category(), "LOCATOR_ISSUE");
        Assert.assertEquals(FailureAnalyzer.analyze(new TimeoutException("timed out")).category(), "SYNCHRONIZATION");
        Assert.assertEquals(FailureAnalyzer.analyze(new StaleElementReferenceException("stale")).category(), "STALE_ELEMENT");
        Assert.assertEquals(FailureAnalyzer.analyze(new AssertionError("expected [a] but found [b]")).category(), "FUNCTIONAL_DEFECT");
        Assert.assertEquals(FailureAnalyzer.analyze(new IllegalStateException("HTTP 503 Service Unavailable")).category(), "SERVER_ERROR");
    }

    @Test
    public void buildsLlmPromptWithContext() {
        String prompt = FailureAnalyzer.buildLlmPrompt("LoginTest.valid", new AssertionError("boom"), "log line 1");
        Assert.assertTrue(prompt.contains("LoginTest.valid"));
        Assert.assertTrue(prompt.contains("log line 1"));
        Assert.assertTrue(prompt.contains("JSON"));
    }
}
