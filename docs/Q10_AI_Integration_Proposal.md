# Q10: AI-Integrated Selenium Automation and Self-Healing Framework (AI Integration Proposal)
**Working code:** `ai/SelfHealingFinder`, `ai/AdaptiveWait`, `ai/FailureAnalyzer`, `ai/PrioritizingInterceptor`
**Tests:** `q10_ai_automation/*`, `testng-q10-ai.xml` | **Apps:** `app_v1.html` -> `app_v2.html` (UI redesign)

**Problem:** 1,000 UI tests, locators break on each release, synchronization problems, slow root-cause analysis, rising maintenance.
**Approach:** add AI *around* the existing Selenium framework in five layers. Rule-based/statistical techniques run locally and are fully implemented here;
LLM-based steps are described with prompts and integration points.

```
Requirements -> [47 AI test generation] -> Selenium tests (POM)
                                              |
                       [46 Self-healing locators] + [48 Adaptive waits]
                                              |
                      Execution -> logs, screenshots, stack traces
                                              |
                      [49 AI failure analysis] -> categorized report / defects
                                              |
                      history of results -> [50 Risk-based test selection]
```

## 46. Self-healing locators
**Idea:** store more than one way to identify an element and, when the locator fails, find the closest match instead of failing.
1. **Learn** - after every successful `findElement` store a *fingerprint*: tag, id, name, classes, type, placeholder, aria-label, data-testid, visible text.
2. **Detect** - `NoSuchElementException` on the primary locator.
3. **Heal** - collect candidates with the same tag, score each against the fingerprint (weighted attribute equality, class-token overlap, normalised text similarity),
   pick the best one above a threshold (0.45).
4. **Report** - log a healing event with a *suggested permanent locator* (test attribute > id > name > text XPath) so developers/testers update the code.
5. **Safety** - below the threshold the test still fails (no false passes); every healing is reviewed.

Demo (`SelfHealingTest`): release 1.0 button `id=loginBtn, text=Login`; release 2.0 `id=auth-submit, text=Log In, class changed, data-testid removed` ->
the old locator is invalid, the framework still clicks the right button. Extensions: visual matching (screenshot/DOM embeddings), neighbour/parent context,
and an LLM that receives the old DOM snippet + new page DOM and proposes a locator (validated before use). Commercial tools: Healenium, Testim, mabl, Applitools.

## 47. AI-assisted test case generation from requirements / user stories
**Pipeline:**
1. Input: user story + acceptance criteria (Jira/Confluence/Word) + UI metadata (page DOM, API spec).
2. LLM prompt generates structured test cases (positive, negative, boundary, security, accessibility) in JSON.
3. Human review (QA approves/edit) - mandatory quality gate.
4. A generator converts approved cases to Selenium/TestNG skeletons using existing page objects and CSV data files.
5. Coverage check: map generated cases back to acceptance criteria to find gaps.

**Prompt template**
```
You are a senior QA engineer. User story: "{story}"
Acceptance criteria: {criteria}
Generate test cases as JSON: id, title, preconditions, steps[], testData, expectedResult, type (positive|negative|boundary|security).
Include at least 3 negative and 2 boundary cases. Do not invent features not in the story.
```
**Example input:** "As a customer I can log in with username and password; after 3 wrong attempts the account is locked."
**Example output (shortened):** TC1 valid login -> dashboard; TC2 wrong password -> error; TC3 third wrong attempt -> "Account locked";
TC4 empty fields -> validation message; TC5 SQL-injection string -> rejected; TC6 correct password after lock -> still locked.
Benefits: faster design, better edge-case coverage. Risks: hallucinated steps (hence review) and sensitive-data leakage (use approved/private models).

## 48. Intelligent wait mechanisms
Implemented as `AdaptiveWait`:
- waits for `document.readyState == complete`;
- polls with exponential back-off (100 ms -> 1 s);
- **learns timeouts**: stores observed wait times per element key; next timeout = 1.5 x slowest observed (3 s - 45 s);
- extension: monitor network idle (pending XHR/fetch), spinner/loader disappearance and DOM-mutation quiet period; ML model predicts expected delay per page/environment.
Result: fewer false failures from slow environments, no unnecessary long fixed sleeps -> shorter execution.

## 49. AI-assisted failure analysis
**Inputs:** stack trace, test log (Log4j), screenshot, DOM snapshot, test name/steps, recent code/UI changes, previous failures.
1. **Rule-based triage (implemented):** `FailureAnalyzer` classifies exception type/message into LOCATOR_ISSUE, SYNCHRONIZATION, STALE_ELEMENT, UI_OVERLAY, FUNCTIONAL_DEFECT, SERVER_ERROR, BROWSER_ENVIRONMENT.
2. **LLM root-cause analysis:** `FailureAnalyzer.buildLlmPrompt(...)` builds the request (stack + logs, screenshot attached to a vision-capable model) and asks for JSON:
   category, probable root cause, suggested fix, confidence.
3. **Clustering:** group failures with similar stack traces/messages - 80 failures often have 3 root causes.
4. **Actions:** auto-create/update tickets, notify the owner, trigger a retry only for environment failures, feed locator failures to self-healing.
5. Dashboard: category trend, flaky-test list, top root causes (the HTML/CSV from `ReportWriter` is the data source).

## 50. AI-driven test optimization
Implemented as `PrioritizingInterceptor` (TestNG `IMethodInterceptor`) reading `ai/test-history.csv`:
`risk = 0.7 x failureRate + 0.3 x recency(lastFailure)`; high-risk tests run first, new tests get medium risk (0.5), `-Dai.prune.below=0.05` skips very stable tests in quick runs.
Further steps:
- **Change-impact analysis** - map code changes (git diff) to affected modules and run only the related tests.
- **Flaky detection** - tests that flip pass/fail without code change are quarantined and fixed.
- **Duplicate/redundant detection** - find tests with identical coverage (embeddings/coverage data) and merge them.
- **Smart scheduling** - balance parallel threads by predicted duration.
- **Tiered pipeline** - smoke (top-risk, 10 min) on every commit, full regression nightly.
Expected effect: failures are found earlier, 30-60% less execution on routine builds while keeping release-level coverage.

## Governance
Keep humans in the loop (approve generated tests and healed locators), log every AI decision, never send credentials or customer data to external models, and track
metrics: healing success rate, false-heal rate, maintenance hours saved, mean time to root cause, execution time.
