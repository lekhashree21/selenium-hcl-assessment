# Selenium Automation Testing - HCL-Style Scenario-Based Assessment (Q1-Q10)

Complete solution of the V.S.B. Engineering College *Selenium Automation Testing - Scenario-Based Assessment* (10 questions / 50 tasks)
as a runnable **Java + Selenium 4 + TestNG + Maven + Log4j2** project. Every scenario is automated against **local HTML apps**
(no internet or third-party site needed) and every question has a written answer in [`docs/`](docs).

## Questions and where to find them
| Q | Topic | Code | Answers |
|---|-------|------|---------|
| 1 | Dynamic locators (XPath / CSS) | `q01_locators` | [docs/Q01](docs/Q01_Dynamic_Locators.md) |
| 2 | Wait mechanisms | `q02_waits` | [docs/Q02](docs/Q02_Wait_Mechanisms.md) |
| 3 | Windows, frames, alerts | `q03_windows_frames_alerts` | [docs/Q03](docs/Q03_Windows_Frames_Alerts.md) |
| 4 | Complex web forms | `q04_forms` | [docs/Q04](docs/Q04_Web_Forms.md) |
| 5 | Dynamic web tables | `q05_web_tables` | [docs/Q05](docs/Q05_Dynamic_Web_Tables.md) |
| 6 | TestNG & data-driven testing | `q06_testng_datadriven` | [docs/Q06](docs/Q06_TestNG_DataDriven.md) |
| 7 | Page Object Model framework | `pages/`, `q07_pom_framework` | [docs/Q07](docs/Q07_POM_Framework.md) |
| 8 | Listeners, logging, reporting | `listeners/`, `reporting/`, `q08_failure_handling` | [docs/Q08](docs/Q08_Failure_Handling.md) |
| 9 | Cross-browser & parallel | `q09_cross_browser` | [docs/Q09](docs/Q09_Cross_Browser.md) |
| 10 | AI-integrated / self-healing | `ai/`, `q10_ai_automation` | [docs/Q10](docs/Q10_AI_Integration_Proposal.md) |

## Project structure
```
├── pom.xml
├── testng.xml                      main suite (Q1-Q8, Q10)
├── testng-q06-parallel.xml         parallel data-driven run
├── testng-q08-failure-demo.xml     intentionally failing tests -> screenshots + failure report
├── testng-crossbrowser.xml         Chrome + Firefox + Edge in parallel
├── testng-q10-ai.xml               risk-based test prioritisation
├── docs/                           written answers, AI proposal, screenshots folder
└── src
    ├── main/java/com/lekhashree/selenium   base, pages, utils, listeners, reporting, ai
    ├── main/resources                      config.properties, log4j2.xml, objectrepository
    └── test/java/...                       q01 ... q10 test classes
        test/resources                      testapp/*.html, testdata/*.csv, ai/test-history.csv
```

## How to run
Prerequisites: **JDK 17+**, **Maven 3.8+**, Google Chrome (Firefox / Edge only for the cross-browser suite).
Driver binaries are downloaded automatically by Selenium Manager.
```bash
mvn clean test                                          # main suite, Chrome
mvn clean test -Dheadless=true                          # headless (CI)
mvn clean test -Dbrowser=firefox                        # another browser
mvn test -DsuiteFile=testng-q06-parallel.xml            # Q6 parallel execution
mvn test -DsuiteFile=testng-crossbrowser.xml            # Q9 cross-browser
mvn test -DsuiteFile=testng-q10-ai.xml                  # Q10 AI prioritisation
mvn test -DsuiteFile=testng-q08-failure-demo.xml        # Q8 failure demo (failures are expected)
```

## Generated output (deliverables)
| Output | Location |
|---|---|
| TestNG HTML/XML reports | `target/surefire-reports/` |
| Custom execution report (per browser) | `target/reports/<browser>/execution-report.html` and `.csv` |
| Screenshots (passed / failed) | `target/screenshots/passed`, `target/screenshots/failed` |
| Execution log | `target/logs/automation.log` |
After a run, copy the best screenshots and the report into `docs/screenshots/` and commit them as evidence.

## Deliverables checklist
- [x] Java Selenium source code for all applicable scenarios
- [x] TestNG XML configuration files (5 suites)
- [x] Maven project structure with reusable utilities
- [x] Screenshot capture for passed and failed tests (generated at run time)
- [x] TestNG + custom execution reports
- [x] Documentation of the approach for every question (`docs/`)
- [x] AI integration proposal with working prototypes (Q10)

## Tech stack
Java 17 | Selenium WebDriver 4.25 | TestNG 7.10 | Maven | Log4j2 | Page Object Model + PageFactory

## Author
Lekhashree B - [GitHub](https://github.com/lekhashree21) | [LinkedIn](https://linkedin.com/in/lekhashree-b-913169327)
