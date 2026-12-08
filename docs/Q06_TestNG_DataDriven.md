# Q6: TestNG Configuration and Data-Driven Testing
**Code:** `q06_testng_datadriven/` | **Data:** `testdata/login_data.csv` | **Suites:** `testng.xml`, `testng-q06-parallel.xml`

## 26. @DataProvider
One test method + one data source replaces 100 scripts. A `@DataProvider` returns `Object[][]`; every row is one test execution
(each row is reported separately). Data can come from CSV, Excel, JSON or a database; here `CsvUtil` reads `login_data.csv`,
so 100 combinations = 100 CSV rows and **zero extra code**.

## 27. Test method
```java
@DataProvider(name = "loginData")
public Object[][] loginData() { return CsvUtil.read("/testdata/login_data.csv"); }

@Test(dataProvider = "loginData")
public void validateLoginWithMultipleDatasets(String username, String password, String expectedMessage) {
    String actual = new BankLoginPage(getDriver()).open(pageUrl("bank_login.html")).login(username, password);
    Assert.assertEquals(actual, expectedMessage);
}
```
The CSV includes valid users, wrong password, empty fields, wrong case and an SQL-injection style input.

## 28. @BeforeMethod, @AfterMethod, @Test
| Annotation | Purpose |
|---|---|
| `@BeforeMethod` | Runs before **every** `@Test` - start browser, open URL (`BaseTest.setUp`) |
| `@Test` | The actual test + assertions |
| `@AfterMethod` | Runs after every `@Test` - quit browser, clear data (`BaseTest.tearDown`) |
Other levels: `@BeforeClass/@AfterClass`, `@BeforeTest/@AfterTest`, `@BeforeSuite/@AfterSuite`. Order: Suite -> Test -> Class -> Method.

## 29. priority, dependsOnMethods, invocationCount
Demonstrated in `TestNgFeaturesTest`:
- `priority = n` - execution order (lower first; default 0). Alphabetical order is used for equal priority.
- `dependsOnMethods = "login"` - runs only if `login` passed, otherwise the test is **skipped** (avoids cascading failures).
- `invocationCount = 3` - same test executed 3 times (stability / repeated-refresh checks).
- Also: `timeOut`, `enabled=false`, `groups`, `retryAnalyzer`.

## 30. Parallel execution
Sequential: 100 logins x ~6 s = ~10 minutes. With 5 threads it is roughly 2 minutes.
```xml
<suite name="Q6 Parallel" parallel="methods" thread-count="3" data-provider-thread-count="3">
```
and `@DataProvider(parallel = true)`. Requirements for thread safety: one `WebDriver` per thread (`DriverFactory` uses `ThreadLocal`),
no shared mutable test data, independent tests. Options: `parallel="methods | classes | tests"`.
Run: `mvn test -DsuiteFile=testng-q06-parallel.xml`
