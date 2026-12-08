# Q9: Cross-Browser Testing and Parallel Execution
**Code:** `base/DriverFactory.java`, `q09_cross_browser/CrossBrowserTest.java`, `testng-crossbrowser.xml`
**Run:** `mvn test -DsuiteFile=testng-crossbrowser.xml` (add `-Dheadless=true` for CI)

## 41. Configuring Chrome, Firefox and Edge
Selenium 4.6+ includes **Selenium Manager**, which downloads the matching driver automatically (no `System.setProperty("webdriver.chrome.driver", ...)`).
```java
WebDriver driver = switch (browser) {
    case "firefox" -> new FirefoxDriver(firefoxOptions);
    case "edge"    -> new EdgeDriver(edgeOptions);
    default        -> new ChromeDriver(chromeOptions);
};
```
The browsers themselves must be installed. Options classes are used for headless mode, window size, etc. (`DriverFactory`).

## 42. Browser parameterization with TestNG XML
```xml
<test name="Firefox Tests">
  <parameter name="browser" value="firefox"/>
  <classes><class name="...CrossBrowserTest"/></classes>
</test>
```
`BaseTest.setUp(@Optional("") String browser)` receives the parameter with `@Parameters("browser")`; without it, `-Dbrowser=` or `config.properties` is used.
If a browser is not installed the tests are **skipped** (not failed).

## 43. Parallel execution
```xml
<suite name="Cross Browser Suite" parallel="tests" thread-count="3">
```
Each `<test>` (one per browser) runs in its own thread. `DriverFactory` stores the driver in a `ThreadLocal`, so threads never share a browser.
Other modes: `parallel="classes"`, `"methods"`, `"instances"`. Thread count should not exceed available CPU/RAM.

## 44. Reasons for browser-specific failures
- Different rendering engines (Blink vs Gecko): CSS, layout, fonts, scroll and overlay behaviour.
- Input differences: `<input type="date">` format and typing behaviour (see the JS-based fix in `CrossBrowserTest`).
- Locator/XPath/CSS support differences and slower rendering -> timing problems that Chrome hides.
- Driver or browser version mismatch, different default settings (pop-ups, downloads, permissions, cookies).
- Browser-specific JavaScript/API support, `Actions`/click implementation details, file-upload and alert handling differences.
- Application bugs that only appear in one engine.

## 45. Cross-browser strategy with separate reports
1. Keep tests browser-neutral (no `if(browser)` in tests); the browser is a parameter only.
2. One `<test>` per browser in the XML, run in parallel; same code base, same data.
3. Results are grouped per browser by `TestListener` -> `ReportWriter` writes `target/reports/chrome|firefox|edge/execution-report.html` plus screenshots.
4. Run Chrome on every commit (fast feedback) and the full 3-browser matrix nightly in CI.
5. Scale-out option: Selenium Grid / Docker (`RemoteWebDriver` + capabilities) or cloud grids (BrowserStack, LambdaTest).
6. Triage: if only one browser fails, compare screenshots and logs first (rendering/locator), then verify manually before logging a defect.
