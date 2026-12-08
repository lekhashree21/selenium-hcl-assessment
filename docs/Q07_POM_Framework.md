# Q7: Automation Framework Using Page Object Model
**Code:** `src/main/java/.../pages`, `q07_pom_framework/EndToEndPurchaseTest.java` | **App:** `testapp/shop.html`

## 31. Limitations of the single-class approach
- Code duplication - the same locator is copied into many scripts.
- A UI change forces edits in many tests (high maintenance cost).
- Test logic, locators and browser actions are mixed - hard to read and review.
- No reuse, no common setup/teardown, difficult parallel execution and team collaboration.

## 32. POM-based design
One class per page/module; each class holds its locators and exposes **business actions** (`loginAs`, `searchFor`, `addToCart`, `checkout`, `payWithUpi`).
Actions that navigate return the next page object (fluent flow). Common logic sits in `BasePage` (waits, click, type).
Modules: `LoginPage`, `HomePage` (search + add to cart), `CartPage`, `PaymentPage`, `OrderConfirmationPage`.

## 33. Page classes vs test classes
| Page classes (`src/main`) | Test classes (`src/test`) |
|---|---|
| Locators and UI interaction | Test scenario / business flow |
| **No assertions** (return values only) | **All assertions** |
| Reusable by any test | Uses page methods only - no `By`, no `findElement` |
A UI change = edit one page class; no test changes.

## 34. PageFactory and Object Repository
- **PageFactory:** `@FindBy` annotations + `PageFactory.initElements(driver, this)` initialise elements lazily (looked up when first used, re-looked up
  on each use through the proxy, which reduces stale-element problems). Used in `BasePage`.
- **Object Repository:** locators kept outside code in `objectrepository/locators.properties` (`order.id=id=orderId`) and loaded with
  `ObjectRepository.get("order.id")`. Used by `OrderConfirmationPage`. Locator changes need no recompilation.

## 35. Maven project structure
```
selenium-hcl-assessment/
├── pom.xml                          # Selenium, TestNG, Log4j2, Surefire
├── testng.xml                       # main suite (+ other suite files)
├── src/main/java/com/lekhashree/selenium/
│   ├── base/        BaseTest, DriverFactory (ThreadLocal, Chrome/Firefox/Edge)
│   ├── pages/       BasePage, LoginPage, HomePage, CartPage, PaymentPage, OrderConfirmationPage
│   ├── utils/       ConfigReader, CsvUtil, ScreenshotUtil, SafeActions, WebTableHelper, ObjectRepository
│   ├── listeners/   TestListener, SuiteListener, RetryAnalyzer
│   ├── reporting/   ReportWriter
│   └── ai/          SelfHealingFinder, AdaptiveWait, FailureAnalyzer, PrioritizingInterceptor
├── src/main/resources/              config.properties, log4j2.xml, objectrepository/locators.properties
├── src/test/java/.../q01 ... q10    test classes
└── src/test/resources/              testapp/*.html, testdata/*.csv, ai/test-history.csv
```
Hybrid framework = POM + data-driven (CSV/DataProvider) + keyword-style reusable utilities + TestNG + Maven + listeners/reporting.
