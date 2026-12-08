# Q8: Failure Handling, Screenshots, Logging and TestNG Listeners
**Code:** `listeners/`, `reporting/ReportWriter.java`, `utils/ScreenshotUtil.java`, `utils/SafeActions.java`, `q08_failure_handling/`
**Demo:** `mvn test -DsuiteFile=testng-q08-failure-demo.xml` (3 intentionally failing tests)

## 36. Automatic screenshot on failure
`TestListener.onTestFailure()` calls `ScreenshotUtil.capture(DriverFactory.getDriver(), testName, "failed")`:
```java
File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
Files.copy(src.toPath(), target/screenshots/failed/<test>_<timestamp>.png);
```
The driver comes from the ThreadLocal, so it also works in parallel runs. Passed tests are captured too (`-Dscreenshot.onPass=false` to disable).

## 37. ITestListener and ISuiteListener
| Listener | Role |
|---|---|
| `ITestListener` | Callbacks per test: `onTestStart`, `onTestSuccess`, `onTestFailure`, `onTestSkipped`, `onFinish(<test>)` - screenshot, logging, collecting results |
| `ISuiteListener` | Once per suite: `onStart` (initialise), `onFinish` (write the final consolidated report) |
Registered once in the suite XML `<listeners>` - no change to test classes. Also available: `IRetryAnalyzer`, `IInvokedMethodListener`, `IReporter`.

## 38. Log4j integration
Dependencies `log4j-api` + `log4j-core`; configuration `src/main/resources/log4j2.xml` writes to console and `target/logs/automation.log`.
```java
private static final Logger log = LogManager.getLogger(MyClass.class);
log.info("Started {} browser", browser);
log.error("FAIL {} -> {}", testName, throwable);
```
Pattern includes timestamp, thread name (important for parallel runs), level and class.

## 39. Exception handling for reliability
- Catch **specific** exceptions and recover: `StaleElementReferenceException` -> re-locate and retry; `ElementClickInterceptedException` -> wait for overlay and retry.
- `SafeActions.clickWithRetry`, `isPresent`, `getTextOrDefault` wrap these patterns.
- Use `try/finally` (or `@AfterMethod(alwaysRun=true)`) so the browser always quits - no zombie drivers.
- `IRetryAnalyzer` re-runs tests that fail because of environment glitches; never use it to hide real defects.
- Do not swallow exceptions silently - log them and rethrow so the report shows the real reason.

## 40. Reporting mechanism
`ReportWriter` collects one row per test: **test name, status, failure reason, category + suggested action, screenshot link, timestamp, duration**
and writes `target/reports/<browser>/execution-report.html` and `.csv` when the suite finishes (`SuiteListener.onFinish`).
Failure category comes from `FailureAnalyzer` (LOCATOR_ISSUE, SYNCHRONIZATION, FUNCTIONAL_DEFECT, SERVER_ERROR ...), which answers management's need for
a centralised, quickly readable nightly failure summary. For 500 nightly tests: publish the HTML/CSV as a CI artifact and send the summary by mail/Slack.
