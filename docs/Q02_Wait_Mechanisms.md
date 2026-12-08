# Q2: Handling Synchronization Issues Using Wait Mechanisms
**Code:** `q02_waits/WaitMechanismTest.java` | **App:** `testapp/bank.html` (balance appears 5-10 s after Login)

## 6. Root cause
Selenium runs faster than the server responds. After `click()` on Login, the script immediately calls `findElement` for the balance,
but the element is not yet in the DOM -> `NoSuchElementException`. It is a **synchronization (timing) problem**, not a wrong locator.
Test `withoutWaitFails` proves this.

## 7. Implicit vs Explicit vs Fluent Wait
| | Implicit | Explicit | Fluent |
|---|---|---|---|
| Scope | Whole driver session (global) | One element / one condition | One element / one condition |
| API | `driver.manage().timeouts().implicitlyWait()` | `WebDriverWait` + `ExpectedConditions` | `FluentWait` |
| Condition | Only element presence | Visible, clickable, text, alert, frame... | Any custom lambda |
| Polling | Fixed by driver | 500 ms default | Configurable |
| Ignore exceptions | No | A few by default | `.ignoring(...)` any exception |
| Best for | Quick scripts | Most real projects | Unpredictable / flaky elements |

> Never mix implicit and explicit waits - the timeouts can add up unpredictably.

## 8. Most appropriate wait: **Explicit Wait**
- The delay (5-10 s) affects **one specific element** (`accountBalance`), so a global implicit wait would slow every other lookup.
- `visibilityOfElementLocated` waits for the exact state we need (present *and* visible), not just presence.
- It returns as soon as the condition is true (e.g. after 5 s, not always 10 s), and fails with a clear `TimeoutException` after the limit.
- `Thread.sleep()` is rejected: it always waits the full time and is still flaky when the server is slower.

## 9. Code
```java
driver.findElement(By.id("loginBtn")).click();
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
WebElement balance = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountBalance")));
System.out.println(balance.getText());
```

## 10. Intelligent (AI-based) waits
Fixed waits are guesses. Intelligent waits learn from execution history:
- **Adaptive timeouts** - record how long each element normally takes and set the next timeout to ~1.5x the slowest observed value; fast screens fail fast, slow screens stop flaking.
- **Smart polling** - exponential back-off (100 ms -> 1 s) reduces load while still reacting quickly.
- **Page-readiness signals** - combine `document.readyState`, pending XHR/fetch calls, spinners and DOM mutation activity instead of waiting for one element only.
- **Anomaly detection** - flag screens that become slower release after release (performance regression) instead of silently increasing timeouts.

Implemented in `ai/AdaptiveWait.java` and demonstrated in `q10_ai_automation/AdaptiveWaitTest.java`.
