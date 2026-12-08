# Q5: Automating Dynamic Web Tables
**Code:** `q05_web_tables/WebTableTest.java`, `utils/WebTableHelper.java` | **App:** `testapp/transactions.html`

## 21. Rows and columns dynamically
```java
int rows = driver.findElements(By.xpath("//table[@id='txnTable']/tbody/tr")).size();
int cols = driver.findElements(By.xpath("//table[@id='txnTable']/thead/tr/th")).size();
```
Never hard-code the count - the table is re-located on every call (`WebTableHelper`), so it keeps working when rows are added.

## 22. XPath for Customer ID C102
```
//table[@id='txnTable']//tr[td[1]='C102']          -> the whole row
//td[text()='C102']/parent::tr                      -> same using the parent axis
```

## 23. Amount and status of that customer
```
//td[text()='C102']/following-sibling::td[3]   -> 3000 (Amount)
//td[text()='C102']/following-sibling::td[4]   -> Pending (Status)
```
Axes used: `following-sibling`, `parent`, (also `preceding-sibling`, `ancestor`, `child`).

## 24. Traversing rows and columns
Outer loop over `tbody/tr`, inner loop over the row's `td` cells; header text becomes the key:
```java
for (WebElement tr : table.findElements(By.xpath(".//tbody/tr"))) {
    List<WebElement> cells = tr.findElements(By.tagName("td"));
    ...
}
```
`WebTableHelper.getAllRows()` returns `List<Map<header,value>>`, `getCellText(row, col)` reads one cell (1-based).

## 25. Validation mechanism
```java
String status = table.getValue("Customer ID", "C102", "Status");   // looks up by key, not by position
Assert.assertEquals(status, "Success");
```
Key-based lookup means the check stays correct when the number or order of rows changes. A missing customer returns `null`/throws a clear message.
