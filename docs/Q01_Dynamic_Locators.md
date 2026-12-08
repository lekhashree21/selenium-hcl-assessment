# Q1: Dynamic Web Element Identification and Locator Strategy
**Code:** `q01_locators/DynamicLocatorTest.java` | **App:** `testapp/login.html` (button ID regenerated on every load)

## 1. Why does the script fail?
The script uses `By.id("login_btn_123")`. The application generates a new ID on every refresh (`login_btn_456`, `login_btn_789`...),
so the hard-coded ID no longer exists in the DOM -> `NoSuchElementException`. A generated ID is not a stable identifier.

## 2. Dynamic XPath / CSS Selector
| Type | Locator |
|------|---------|
| XPath `starts-with` | `//button[starts-with(@id,'login_btn_')]` |
| XPath `contains` | `//button[contains(@id,'login_btn')]` |
| XPath by text | `//button[normalize-space()='Login']` |
| CSS prefix | `button[id^='login_btn_']` |
| CSS contains | `button[id*='login_btn']` |
| CSS test attribute | `[data-testid='login-submit']` |

## 3. Absolute vs Relative XPath
| Absolute XPath | Relative XPath |
|---|---|
| Starts at the root with a single `/` | Starts anywhere with `//` |
| `/html/body/div[2]/form/button` | `//button[@type='submit']` |
| Breaks when any parent tag or position changes | Depends only on the target's own attributes |
| Hard to read and maintain | Short, readable, flexible |
| Not recommended | Recommended |

## 4. Locator strategy for stability
1. Ask developers to add test attributes (`data-testid`, `data-qa`) - the most stable option.
2. Prefer stable `name`, `aria-label`, class, or visible text.
3. Use partial matching (`starts-with`, `contains`, `^=`, `*=`) only for the dynamic part of an attribute.
4. CSS is faster; use XPath when text matching or parent/sibling traversal is required.
5. Avoid absolute XPath, index-based locators and auto-generated IDs.
6. Keep locators in page classes / object repository (Q7) so a change is fixed in one place.
7. Combine with explicit waits (Q2) and self-healing (Q10) for extra stability.

## 5. Java snippet
```java
WebElement login = driver.findElement(By.xpath("//button[starts-with(@id,'login_btn_')]"));
login.click();
```
