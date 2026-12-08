# Q3: Multiple Windows, Frames and JavaScript Alerts
**Code:** `q03_windows_frames_alerts/WindowFrameAlertTest.java` | **Apps:** `insurance.html`, `policy.html`, `customer.html`

## 11. Switching from parent to child window
Every window has a unique handle. Save the parent handle, click the button, **wait until 2 windows exist**, then switch to the handle that is not the parent.
```java
String parent = driver.getWindowHandle();
driver.findElement(By.id("policyDetailsBtn")).click();
wait.until(ExpectedConditions.numberOfWindowsToBe(2));
for (String handle : driver.getWindowHandles()) {
    if (!handle.equals(parent)) { driver.switchTo().window(handle); break; }
}
```

## 12. Identifying and switching to the iframe
Elements inside an iframe are invisible to the main driver context. Switch by id/name, index or WebElement:
```java
wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("customerFrame")));
```
(`driver.switchTo().frame(0)` and `driver.switchTo().frame(webElement)` also work. The ExpectedCondition waits for the frame to load.)

## 13. Retrieving customer information
After switching, use normal locators; return with `defaultContent()` (top) or `parentFrame()` (one level up):
```java
String name = driver.findElement(By.id("custName")).getText();
driver.switchTo().defaultContent();
```

## 14. JavaScript confirmation alert
Alerts are not part of the DOM - use the `Alert` interface:
```java
Alert alert = wait.until(ExpectedConditions.alertIsPresent());
alert.getText();     // read message
alert.accept();      // OK        | alert.dismiss(); -> Cancel
// alert.sendKeys("text") only for prompt() alerts
```

## 15. Complete flow
See `handleWindowFrameAndAlert()`: login -> Policy Details -> switch window -> validate policy number -> switch frame -> validate customer
details -> back to default content -> Delete Policy -> accept alert -> validate message -> close child -> switch to parent.
`dismissAlertCancelsDeletion()` covers the negative path.

**Common mistakes:** forgetting to wait for the new window, forgetting `defaultContent()`, using the closed window's handle after `driver.close()`.
