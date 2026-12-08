# Q4: Automating Complex Web Forms and User Interactions
**Code:** `q04_forms/RegistrationFormTest.java` | **App:** `testapp/admission.html`

## 16. Methods per element
| Element | Selenium approach |
|---|---|
| Text box | `clear()`, `sendKeys("text")`, `getAttribute("value")` |
| Radio button | `click()`, verify with `isSelected()` |
| Dropdown | `Select` class: `selectByVisibleText / ByValue / ByIndex` |
| Checkboxes | `isEnabled()`, `isSelected()`, `click()` only if not already selected |
| File upload | `sendKeys("absolute/path/file.pdf")` on `<input type="file">` |
| Submit button | `click()` after `elementToBeClickable` wait |

## 17. Select class
```java
Select dept = new Select(driver.findElement(By.id("department")));
dept.isMultiple();                 // false -> single select
dept.selectByVisibleText("ECE");
dept.getFirstSelectedOption();
```
**Multi-select** (`<select multiple>`): `selectBy...` can be called repeatedly, `getAllSelectedOptions()`, `deselectByVisibleText()`, `deselectAll()`.
`deselect*` on a single-select throws `UnsupportedOperationException`.
**Dynamic dropdown:** wait until the options are loaded before creating `Select`:
`wait.until(d -> new Select(d.findElement(By.id("department"))).getOptions().size() > 1);`

## 18. Dynamically enabled checkboxes
Select the department first, then wait for the checkbox to become clickable:
```java
department.selectByVisibleText("ECE");
wait.until(ExpectedConditions.elementToBeClickable(By.id("skillVlsi")));
```
Use `isEnabled()` to assert that checkboxes of other departments are still disabled (negative validation).

## 19. Upload a certificate
No dialog automation (Robot/AutoIt) is needed:
```java
driver.findElement(By.id("certificate")).sendKeys("C:\\files\\certificate.pdf");
```
The path must be absolute and the file must exist; the test creates a temporary file so it runs on any machine.

## 20. Script and validation
See `completeRegistrationProcess()`: validates radio selection, department value, enabled/disabled checkboxes, multi-select count, uploaded file name and the
final summary text. `submitWithoutMandatoryFieldsShowsError()` validates the negative scenario.
