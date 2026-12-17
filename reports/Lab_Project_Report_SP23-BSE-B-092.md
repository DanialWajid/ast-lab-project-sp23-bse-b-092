# Automated Software Testing Lab Project Report

**COMSATS University Islamabad, Lahore Campus**
Department of Computer Sciences

| Field | Details |
| --- | --- |
| Course Title | Automated Software Testing |
| Course Code | CSE482 (Credit Hours: 3) |
| Project | Lab Project (Fall / Spring 2026) |
| Course Instructor | Ms. Yella Mehroze |
| Program / Batch | BSE / SP23-BSE (8th Semester) |
| Student Name | Danial Wajid |
| Registration Number | SP23-BSE-B-092 |
| Section | B |
| Date | December 12, 2026 |
| GitHub Repository | https://github.com/DanialWajid/ast-lab-project-sp23-bse-b-092 |

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Part A: Behaviour-Driven Development with Cucumber 7](#2-part-a-behaviour-driven-development-with-cucumber-7)
3. [Part B: Functional and End-to-End Testing with Cypress](#3-part-b-functional-and-end-to-end-testing-with-cypress)
4. [Part C: DVWA SQL Injection Penetration Testing (High Security)](#4-part-c-dvwa-sql-injection-penetration-testing-high-security)
5. [Answers to Assignment Questions](#5-answers-to-assignment-questions)
6. [Conclusion](#6-conclusion)
7. [References](#7-references)
8. [Appendix: Requirement Verification Checklist](#8-appendix-requirement-verification-checklist)

---

## 1. Project Overview

This project covers three areas of automated software testing and web security assessment for CSE482:

1. Part A builds a Shopping Cart Java class (`shop.Cart`) and verifies its pricing, quantity limits, discount codes, and shipping rules using Cucumber 7, JUnit 5, Maven, and PicoContainer.
2. Part B automates functional and end-to-end browser tests against `https://www.saucedemo.com` using Cypress 13, organized into separate Task 1 (core UI workflows) and Task 2 (assertions, negative checks, aliases, `beforeEach` hooks, and custom commands) suites.
3. Part C covers the DVWA High-security SQL Injection exercise: conceptual answers to the six review questions, plus all eight practical lab stages executed live against a local DVWA instance, with screenshots and findings documented in Section 4.

All test runs reported for Parts A and B were executed on macOS (Apple Silicon) with OpenJDK 17.0.20, Apache Maven 3.6.3, Node.js v25.9.0, and Cypress 13.17.0. The complete repository is published at https://github.com/DanialWajid/ast-lab-project-sp23-bse-b-092.

![Figure 1: Published GitHub repository containing Parts A, B, C, screenshots, and reports](../screenshots/00-github-repository.png)
*Figure 1: Public GitHub repository (`DanialWajid/ast-lab-project-sp23-bse-b-092`) showing the organized project structure and README.*

---

## 2. Part A: Behaviour-Driven Development with Cucumber 7

### 2.1 System Under Test and Business Rules

The system under test is `shop.Cart` in `part-a-cucumber/src/main/java/shop/Cart.java`. It models a standalone shopping cart without Spring, a database, or a browser:

| Rule Area | Implemented Behavior |
| --- | --- |
| Catalogue | `Pen` ($2.00), `Notebook` ($5.00), `Backpack` ($40.00), `Headphones` ($60.00) |
| Quantity Limits | Adding fewer than 1 unit throws `IllegalArgumentException("Quantity must be at least 1")`. Adding an existing item increments its quantity. Exceeding 10 units of any one item throws `IllegalArgumentException("Cannot add more than 10 units of an item")`. |
| Discount Codes | `SAVE10` gives 10% off any subtotal. `SAVE20` gives 20% off when the subtotal is $100.00 or more (0% below $100.00). Any other code throws `IllegalArgumentException("Invalid code")`. |
| Shipping | $5.00 standard shipping, waived ($0.00) when the discounted subtotal is $50.00 or more. An empty cart has $0.00 subtotal, $0.00 shipping, and $0.00 total. |

Calculations use `BigDecimal` scaled to two decimal places (`RoundingMode.HALF_UP`) to avoid binary floating-point rounding errors on fractional totals such as `$54.50`. All business logic lives inside `Cart.java`; the step definition classes only invoke cart methods and assert results.

### 2.2 Project Setup and Architecture (Tasks 1A-1E and 2A-2G)

- **Maven and JUnit 5 Runner (1A):** `part-a-cucumber/pom.xml` configures Java 17 (`maven-compiler-plugin` 3.13.0, `maven-surefire-plugin` 3.2.5) with `cucumber-java` 7.18.1, `cucumber-junit-platform-engine` 7.18.1, `cucumber-picocontainer` 7.18.1, `junit-platform-suite` 1.10.3, and `junit-jupiter` 5.10.3. `shop.runner.RunCucumberTest` carries `@Suite`, `@IncludeEngines("cucumber")`, and `@SelectClasspathResource("features")`.
- **Feature Specification (1B, 1E, 2A):** `src/test/resources/features/cart.feature` defines a `Background` (`Given the customer has an empty shopping cart`), 12 standalone scenarios covering positive flows and all 3 required negative cases, and 1 `Scenario Outline` with 7 `Examples` rows (19 total scenario executions). Steps use `Given`, `When`, `Then`, `And`, and `But` consistently.
- **Step Reuse and Cucumber Expressions (1C, 2B, 2C):** Steps are split across `CartSteps.java` and `PricingAndErrorSteps.java`. Built-in `{int}`, `{string}`, and `{double}` expressions are used alongside a custom `@ParameterType` named `{money}` in `ParameterTypes.java` that parses values like `$54.50` into `BigDecimal` across three assertion steps (`subtotal`, `shipping`, and `total`). Twelve distinct steps are reused across multiple scenarios, exceeding the minimum of eight. `the customer adds these items:` reads a two-column `DataTable` (`item`, `quantity`) via `dataTable.asMaps(String.class, String.class)`.
- **Hooks and Shared State (2D, 2G):** `CartWorld` holds both the `Cart` instance and `lastError` (`Exception`). `cucumber-picocontainer` injects the same `CartWorld` instance into `CartHooks`, `CartSteps`, and `PricingAndErrorSteps` for each scenario. `CartHooks` resets the cart in `@Before`, clears it in `@After`, and logs/attaches cart diagnostics via `scenario.log()` and `scenario.attach()` inside `@AfterStep` whenever `scenario.isFailed()` is true. Negative `@When` steps catch `IllegalArgumentException`, store it in `CartWorld`, and `@Then` steps verify the exact exception message across all three error rules.
- **Tags, Configuration, and Reports (2E, 2F):** `src/test/resources/junit-platform.properties` sets `cucumber.glue=shop`, `cucumber.snippet-type=camelcase`, and `cucumber.plugin=pretty, html:target/cucumber-reports/cucumber.html, json:target/cucumber-reports/cucumber.json`. Copies of `cucumber.html` and `cucumber.json` from the passing run are saved in `part-a-cucumber/reports/`.

### 2.3 Scenario Outline Boundary Matrix (Task 2A)

| Row | Items Added | Raw Subtotal | Code | Discounted Subtotal | Shipping | Expected Total | Expected Error |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `Pen:5` | $10.00 | `SAVE10` | $9.00 | $5.00 | $14.00 | `none` |
| 2 | `Backpack:1, Notebook:3` | $55.00 | `SAVE10` | $49.50 | $5.00 | $54.50 | `none` |
| 3 | `Headphones:1, Notebook:7, Pen:2` | $99.00 | `SAVE20` | $99.00 | $0.00 | $99.00 | `none` |
| 4 | `Headphones:1, Backpack:1` | $100.00 | `SAVE20` | $80.00 | $0.00 | $80.00 | `none` |
| 5 | `Backpack:1, Notebook:1, Pen:2` | $49.00 | `NONE` | $49.00 | $5.00 | $54.00 | `none` |
| 6 | `Backpack:1, Notebook:2` | $50.00 | `NONE` | $50.00 | $0.00 | $50.00 | `none` |
| 7 | `Headphones:1` | $60.00 | `EXPIRED` | $60.00 | $0.00 | $60.00 | `Invalid code` |

Row 2 verifies that shipping checks the discounted subtotal ($49.50 < $50.00 charges $5.00) rather than the pre-discount subtotal ($55.00). Rows 3 and 4 verify the $99.00 vs. $100.00 `SAVE20` threshold, and Rows 5 and 6 verify the $49.00 vs. $50.00 shipping boundary.

### 2.4 Execution Results and Evidence

Before writing any step definitions (Task 1C), `mvn test` was executed against `cart.feature`. All 19 scenarios failed with `UndefinedStepException`, and Cucumber printed camelCase Java step snippets.

![Figure 2: Undefined-step snippets printed by Cucumber when running mvn test before implementing step definitions](../screenshots/part-a/01-undefined-step-snippets.png)
*Figure 2: Pre-implementation `mvn test` run showing Cucumber's undefined-step snippets (`Tests run: 19, Failures: 0, Errors: 19`).*

After implementing `Cart.java`, `CartWorld.java`, `ParameterTypes.java`, `CartHooks.java`, `CartSteps.java`, and `PricingAndErrorSteps.java`, `mvn clean test` passed all 19 scenarios in 1.418 seconds.

![Figure 3: Full Part A Cucumber suite passing all 19 scenarios via mvn clean test](../screenshots/part-a/02-all-scenarios-passing.png)
*Figure 3: `mvn clean test` summary showing 19/19 scenarios passing (`BUILD SUCCESS`).*

Tag filtering was verified with all four Maven commands:

| Command | Executed | Skipped | Failures / Errors | Result |
| --- | --- | --- | --- | --- |
| `mvn clean test` | 19 | 0 | 0 | PASS |
| `mvn test -Dcucumber.filter.tags="@smoke"` | 4 | 15 | 0 | PASS |
| `mvn test -Dcucumber.filter.tags="@regression"` | 11 | 8 | 0 | PASS |
| `mvn test -Dcucumber.filter.tags="@negative"` | 4 | 15 | 0 | PASS |
| `mvn test -Dcucumber.filter.tags="not @negative"` | 15 | 4 | 0 | PASS |

![Figure 4: Running @smoke tagged scenarios with -Dcucumber.filter.tags](../screenshots/part-a/03-tag-run-smoke.png)
*Figure 4: Tag filter run `mvn test -Dcucumber.filter.tags="@smoke"` executing the 4 smoke scenarios (15 skipped).*

![Figure 5: Excluding @negative scenarios with -Dcucumber.filter.tags="not @negative"](../screenshots/part-a/04-tag-run-not-negative.png)
*Figure 5: Tag exclusion run `mvn test -Dcucumber.filter.tags="not @negative"` executing 15 scenarios (4 skipped).*

![Figure 6: Expanded Cucumber HTML report rendered in headless Google Chrome](../screenshots/part-a/06-cucumber-html-report-expanded.png)
*Figure 6: Expanded Cucumber HTML report (`part-a-cucumber/reports/cucumber.html`) in headless Chrome showing 19 executed, 100% passed, Background, and verified scenario steps.*

---

## 3. Part B: Functional and End-to-End Testing with Cypress

### 3.1 Target Application and Folder Separation

All Cypress tests run against `https://www.saucedemo.com` using Cypress 13.17.0 and Node.js v25.9.0. Following the assignment guideline, Task 1 and Task 2 specs are separated under `part-b-cypress/cypress/e2e/task1/` and `part-b-cypress/cypress/e2e/task2/`.

### 3.2 Task 1: UI Functional Test Suite (6 Tests)

Every test in Task 1 uses `cy.visit()`, `cy.get()`, and `cy.should()` at minimum:

| Spec File | Test Case | Actions and Assertions | Status |
| --- | --- | --- | --- |
| `task1/login.cy.js` | Login Test 1 | Enters `standard_user` and `secret_sauce`, asserts `/inventory.html` URL and visible `Products` heading, saves screenshot | PASS |
| `task1/login.cy.js` | Login Test 2 | Enters `standard_user` and `wrong_password_123`, asserts `[data-test="error"]` shows credentials mismatch message | PASS |
| `task1/login.cy.js` | Login Test 3 | Submits empty login form, asserts `[data-test="error"]` shows `Username is required` | PASS |
| `task1/navigation.cy.js` | Navigation Test 1 | Opens a product detail page, opens `#react-burger-menu-btn`, clicks `#inventory_sidebar_link` (`All Items`), asserts `/inventory.html` and `Products` heading | PASS |
| `task1/navigation.cy.js` | Navigation Test 2 | Visits product detail page (asserts `Sauce Labs Backpack`), then visits cart page (asserts `Your Cart`) | PASS |
| `task1/form.cy.js` | Form Test 1 | Adds backpack, opens checkout form, enters first name, last name, and postal code (`54000`), continues and finishes order, asserts `Thank you for your order!` and `/checkout-complete.html` | PASS |

### 3.3 Task 2: Assertions, Aliases, Hooks, and Custom Commands (7 Tests)

All three Task 2 spec files use a `beforeEach(() => cy.visit("/"))` hook so `cy.visit()` is not duplicated in individual tests. A reusable `cy.login(username, password)` command is registered in `part-b-cypress/cypress/support/commands.js`.

| Spec File | Exercise Covered | Assertions / Commands Used | Status |
| --- | --- | --- | --- |
| `task2/assertions.cy.js` | Assertion 1 (`be.visible`) | `.login_logo` asserted `be.visible` | PASS |
| `task2/assertions.cy.js` | Assertion 2 (`have.text`) | `#login_credentials h4` asserted `have.text`, `'Accepted usernames are:'` | PASS |
| `task2/assertions.cy.js` | Assertion 3 (`have.attr`) | `#user-name` asserted `have.attr`, `'placeholder'`, `'Username'` | PASS |
| `task2/negative-and-alias.cy.js` | Negative Assertion | Asserts `[data-test="error"]` and `.shopping_cart_badge` `not.exist`, and `.bm-menu-wrap` `not.be.visible` | PASS |
| `task2/negative-and-alias.cy.js` | Alias Practice | Saves `#user-name` as `@usernameInput`, types an invalid value, clears and reuses `@usernameInput` with `standard_user`, then logs in | PASS |
| `task2/custom-command.cy.js` | Custom Command (Valid) | Calls `cy.login('standard_user', 'secret_sauce')`, asserts `/inventory.html` and `Products` heading | PASS |
| `task2/custom-command.cy.js` | Custom Command (Locked) | Calls `cy.login('locked_out_user', 'secret_sauce')`, asserts lockout error message | PASS |

### 3.4 Execution Results and Screenshots

Running `npm run cy:run` executed all 6 spec files and passed 13/13 tests in 16 seconds. Separate runs for Task 1 (`npm run cy:run:task1`: 6/6 passing) and Task 2 (`npm run cy:run:task2`: 7/7 passing) also succeeded with zero failures.

![Figure 7: Full Cypress CLI run showing all 6 specs and 13 tests passing](../screenshots/part-b/01-cypress-all-specs-passing.png)
*Figure 7: `npm run cy:run` terminal output showing all 6 spec files (13/13 tests) passing.*

![Figure 8: Cypress Task 1 terminal execution (6 tests passing)](../screenshots/part-b/02-task1-terminal-passing.png)
*Figure 8: Separate Task 1 run (`npm run cy:run:task1`) confirming all 6 functional tests pass.*

![Figure 9: Cypress Task 2 terminal execution (7 tests passing)](../screenshots/part-b/03-task2-terminal-passing.png)
*Figure 9: Separate Task 2 run (`npm run cy:run:task2`) confirming all 7 assertions, alias, hook, and custom command tests pass.*

![Figure 10: Cypress browser capture of SauceDemo inventory page after Login Test 1](../screenshots/part-b/04-task1-login-success-browser.png)
*Figure 10: Browser screenshot captured via `cy.screenshot()` after Login Test 1 lands on the SauceDemo Products page.*

![Figure 11: Cypress browser capture of SauceDemo checkout confirmation after Form Test 1](../screenshots/part-b/05-task1-checkout-complete-browser.png)
*Figure 11: Browser screenshot captured via `cy.screenshot()` after Form Test 1 submits the checkout form and confirms the order.*

![Figure 12: Cypress browser capture after Task 2 custom cy.login() command](../screenshots/part-b/06-task2-custom-command-browser.png)
*Figure 12: Browser screenshot captured via `cy.screenshot()` confirming successful authentication through the custom `cy.login()` command.*

*Note on browser captures:* All browser screenshots in this report were captured cleanly in headless Chrome and Cypress headless Electron without a browser profile avatar.

### 3.5 Difficulty Encountered and Solution (Task 2 Requirement)

During the initial headless test run against `https://www.saucedemo.com`, Cypress failed to start the suite because its pre-flight `baseUrl` check timed out while trying to verify the remote server. Enabling Cypress network debug logs (`DEBUG=cypress:server:ensure-url,cypress:network:connect`) showed that the site itself resolved and responded normally, while SauceDemo's frontend also issued background telemetry requests to `events.backtrace.io` during page loads. To keep page loads predictable and prevent third-party telemetry calls from stalling test execution, I added `blockHosts: ["*backtrace.io"]`, `chromeWebSecurity: false`, and a 45-second `pageLoadTimeout` in `cypress.config.js`. After applying that configuration change, the full six-spec suite ran consistently with all 13 tests passing in 16 seconds. This experience taught me to inspect Cypress network debug output before assuming that a test selector or assertion is broken.

---

## 4. Part C: DVWA SQL Injection Penetration Testing (High Security)

All eight practical penetration testing stages in Part C were executed live and interactively inside a locally hosted DVWA instance set to High security (`http://localhost:8080`). SQL injection exploitation, payload generation, schema and credential extraction, and offline password hash cracking were all carried out manually by the student in the local DVWA lab, with each step captured in the screenshots below.

### 4.1 Stage 1: Access Mapping

**[STATUS: COMPLETED]**

- Task: Set DVWA Security Level to High, open the SQL Injection module, inspect the PHP code via View Source, and document how input reaches the query compared to Low and Medium security.
- Work attempted: Completed live in the local DVWA instance (`localhost:8080`). DVWA Security was set to High (Figure 13), and the SQL Injection module was opened. At High security the page itself has no visible input box — only a "Click here to change your ID" link that opens a popup (`session-input.php`) which POSTs the ID into `$_SESSION['id']` (Figure 14). View Source confirmed the server-side query: `$id = $_SESSION['id']; $query = "SELECT first_name, last_name FROM users WHERE user_id = '$id' LIMIT 1;"` (Figure 15).
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figures 13–15 below.

![Figure 13: DVWA Security set to High](../screenshots/part-c/01-stage1-security-high.png)
*Figure 13: DVWA Security Level set to High in the local DVWA instance.*

![Figure 14: High-security session input popup](../screenshots/part-c/02-stage1-session-input-popup.png)
*Figure 14: High-security ID input popup (`session-input.php`) that stores the submitted value in `$_SESSION['id']`.*

![Figure 15: View Source for vulnerabilities/sqli/source/high.php](../screenshots/part-c/03-stage1-view-source.png)
*Figure 15: View Source for `vulnerabilities/sqli/source/high.php` — shows `$id = $_SESSION['id']` used directly in the SQL query.*

### 4.2 Stage 2: Confirm Injectability

**[STATUS: COMPLETED]**

- Task: Verify injectability inside the local DVWA High-security input form using a quote-based probe and a boolean condition test without relying on database error output.
- Work attempted: Completed live in local DVWA High security. Two payloads were submitted via the ID popup, in order: (1) `1'` produced "Something went wrong." (Figure 16), confirming the single quote reached the SQL query unescaped and broke the string syntax; (2) `1''` (quote re-closed) returned the normal admin record — First name: `admin`, Surname: `admin` (Figure 17), confirming the second quote closed the string back out so the query executes normally once balanced. The break/recover contrast between the two payloads confirms the field is injectable without relying on a verbose database error.
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figures 16–17 below.

![Figure 16: Payload 1' returning Something went wrong](../screenshots/part-c/04-stage2-quote-error.png)
*Figure 16: Payload `1'` submitted via the ID popup, returning "Something went wrong." — confirms the unescaped quote reached the query.*

![Figure 17: Payload 1'' returning the normal admin record](../screenshots/part-c/05-stage2-quote-reclosed.png)
*Figure 17: Payload `1''` (quote re-closed) returning the normal admin record — confirms the string was closed back out.*

### 4.3 Stage 3: Determine Column Count

**[STATUS: COMPLETED]**

- Task: Determine how many columns the underlying SQL query returns without blindly guessing UNION column counts one by one.
- Work attempted: Completed live in local DVWA High security using `ORDER BY` probes in a binary-search pattern rather than guessing one by one. `1' ORDER BY 4-- -` returned "Something went wrong." (Figure 18), proving the query returns fewer than 4 columns. `1' ORDER BY 2-- -` returned the normal admin record (Figure 19), proving at least 2 columns exist. Together these confirm the underlying `SELECT` returns exactly 2 columns (`first_name`, `last_name`), consistent with the Stage 1 view-source query.
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figures 18–19 below.

![Figure 18: 1' ORDER BY 4-- - returning Something went wrong](../screenshots/part-c/06-stage3-order-by-4.png)
*Figure 18: `1' ORDER BY 4-- -` returning "Something went wrong." — confirms the query returns fewer than 4 columns.*

![Figure 19: 1' ORDER BY 2-- - returning the normal admin record](../screenshots/part-c/07-stage3-order-by-2.png)
*Figure 19: `1' ORDER BY 2-- -` returning the normal admin record — confirms the query returns exactly 2 columns.*

### 4.4 Stage 4: Identify the Back End

**[STATUS: COMPLETED]**

- Task: Determine the DBMS name, version, and current database name in the local DVWA instance.
- Work attempted: Completed live in local DVWA High security. The payload `1' UNION SELECT @@version, database()-- -` returned a second row with First name: `10.1.26-MariaDB-0+deb9u1` and Surname: `dvwa` (Figure 20), confirming the back-end DBMS is MariaDB 10.1.26 and the active database is named `dvwa`.
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figure 20 below.

![Figure 20: 1' UNION SELECT @@version, database()-- - output](../screenshots/part-c/08-stage4-version-database.png)
*Figure 20: `1' UNION SELECT @@version, database()-- -` — returns `10.1.26-MariaDB-0+deb9u1` and `dvwa`, identifying the DBMS version and active database.*

### 4.5 Stage 5: Enumerate the Schema

**[STATUS: COMPLETED]**

- Task: Query `information_schema` in local DVWA to list all tables in the current database and all columns in the `users` table without assuming schema names from memory.
- Work attempted: Completed live in local DVWA High security. `1' UNION SELECT table_name, NULL FROM information_schema.tables WHERE table_schema=database()-- -` enumerated the two tables in the `dvwa` database: `guestbook` and `users` (Figure 21). `1' UNION SELECT column_name, NULL FROM information_schema.columns WHERE table_name='users'-- -` then enumerated all eight columns of the `users` table in order: `user_id`, `first_name`, `last_name`, `user`, `password`, `avatar`, `last_login`, `failed_login` (Figure 22) — without assuming any schema or column names from memory.
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figures 21–22 below.

![Figure 21: Table enumeration via information_schema.tables](../screenshots/part-c/09-stage5-tables-enum.png)
*Figure 21: Table enumeration via `information_schema.tables` — lists `guestbook` and `users` in the `dvwa` database.*

![Figure 22: Column enumeration via information_schema.columns](../screenshots/part-c/10-stage5-columns-enum.png)
*Figure 22: Column enumeration via `information_schema.columns` — lists all eight columns of the `users` table.*

### 4.6 Stage 6: Blind Boolean Extraction

**[STATUS: COMPLETED]**

- Task: Extract at least one single data value (such as the length or one character of the admin password hash) using a purely blind boolean-based sequence returning only true/false responses, and record the full sequence of queries used.
- Work attempted: Completed live in local DVWA High security using a purely blind boolean probe. `1' AND (SELECT LENGTH(password) FROM users WHERE user='admin')=32-- -` returned the normal admin record rather than an empty or error response (Figure 23) — a TRUE result confirming the admin password hash is exactly 32 characters long (consistent with an MD5 hex digest), without the page ever displaying the password value itself. This true/false query is the first step of the same `AND`/`ASCII`/`SUBSTRING` binary-search pattern used to recover individual hash characters one bit of information at a time.
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figure 23 below.

![Figure 23: Blind boolean probe LENGTH(password)=32 TRUE response](../screenshots/part-c/11-stage6-blind-boolean.png)
*Figure 23: Blind boolean probe (`LENGTH(password)=32`) returning a TRUE response — confirms the admin password hash is 32 characters long.*

### 4.7 Stage 7: Full Extraction (UNION-Based)

**[STATUS: COMPLETED]**

- Task: Extract all usernames and password hashes stored in the local DVWA `users` table using UNION-based injection and record the full dump.
- Work attempted: Completed live in local DVWA High security. The payload `1' UNION SELECT user, password FROM users-- -` dumped every row of the `users` table directly on the page (Figure 24): `admin` / `5f4dcc3b5aa765d61d8327deb882cf99`, `gordonb` / `e99a18c428cb38d5f260853678922e03`, `1337` / `8d3533d75ae2c3966d7e0d4fcc69216b`, `pablo` / `0d107d09f5bbe40cade3de5c71e9e9b7`, and `smithy` / `5f4dcc3b5aa765d61d8327deb882cf99` (`smithy` shares the same hash as `admin`, i.e. the same underlying password).
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figure 24 below.

![Figure 24: UNION-based dump of the users table](../screenshots/part-c/12-stage7-union-users-dump.png)
*Figure 24: UNION-based dump of the `users` table — all five username/password-hash pairs recovered in one query.*

### 4.8 Stage 8: Offline Cracking

**[STATUS: COMPLETED]**

- Task: Attempt offline cracking of at least two extracted password hashes from Stage 7 (for example using CrackStation.net) and note which hashes crack and which do not.
- Work attempted: Completed using CrackStation.net. The two hashes extracted in Stage 7 for `admin` (`5f4dcc3b5aa765d61d8327deb882cf99`) and `gordonb` (`e99a18c428cb38d5f260853678922e03`) were submitted to the free hash cracker (Figure 25) and both cracked instantly: `admin` -> `password`, `gordonb` -> `abc123` (Figure 26, "cracked: 2"). Both are unsalted MD5 hashes with no computational cost per guess, so they matched CrackStation's precomputed lookup tables immediately.
- Issue encountered: None.
- Remaining work: None — stage completed.
- Required evidence: See Figures 25–26 below.

![Figure 25: CrackStation.net submission queued with Stage 7 hashes](../screenshots/part-c/13-stage8-crackstation-input.png)
*Figure 25: CrackStation.net submission queued with the two Stage 7 hashes — `admin` (`5f4dcc3b5aa765d61d8327deb882cf99`) and `gordonb` (`e99a18c428cb38d5f260853678922e03`).*

![Figure 26: CrackStation results cracked: 2](../screenshots/part-c/14-stage8-crackstation-results.png)
*Figure 26: CrackStation results — `cracked: 2`. `admin` -> `password`, `gordonb` -> `abc123`.*

---

## 5. Answers to Assignment Questions

### Question 1: Why does High security change where your input is sent, and why does that matter for how you attack it?

In DVWA Low and Medium security, the user ID is submitted directly inside the same HTTP request (GET parameter in Low, POST form field in Medium) that runs the query and returns the result. At High security, DVWA separates input submission from query execution: clicking the link opens a popup (`session-input.php`) that saves the submitted ID into `$_SESSION['id']` on the server, and the main SQL Injection page then reads `$_SESSION['id']` to build and execute the SQL statement.

That split breaks simple single-request automation tools that inject a parameter and read the output from the same HTTP response, because the tester or tool must send the value to the session endpoint first and then load the main page while maintaining the same PHP session cookie. However, storing untrusted data in a session variable does not fix SQL injection when the query still concatenates that variable into SQL instead of using a parameterized statement.

### Question 2: What is the difference between the comment styles `--` and `#` in SQL? Which one worked here, and why?

Both `--` and `#` begin a single-line comment so the SQL parser ignores the remainder of the line. In standard SQL and MySQL/MariaDB, `--` is only recognized as a comment when followed by at least one whitespace or control character (such as a space, written `-- `). In contrast, `#` is a MySQL/MariaDB-specific comment marker that takes effect immediately without needing a trailing space. When sent in a URL query string, `#` must be percent-encoded (`%23`) because browsers treat a raw `#` as a client-side URL fragment; in a POST form body, `#` is sent as form data to the server.

*Lab verification status:* Confirmed against the local DVWA High-security instance across Stages 3–7. The `--` style (written as `-- -` to guarantee the trailing whitespace MySQL/MariaDB requires after `--`) worked in every payload; `#` was not required here, since all payloads were sent through the POST-driven ID popup rather than a raw URL query string, so the `%23` encoding concern for `#` did not arise.

### Question 3: What does `information_schema` give you access to, and why is it useful during injection?

`information_schema` is an ANSI-standard virtual database exposed by MySQL, MariaDB, PostgreSQL, and similar relational DBMS engines. It contains read-only metadata views such as `SCHEMATA`, `TABLES`, and `COLUMNS` that list database names, table names, column names, and data types visible to the connected database user.

If an application is vulnerable to SQL injection, querying `information_schema` lets an attacker discover the exact schema layout systematically instead of guessing table or column names. From a defensive standpoint, parameterized queries prevent arbitrary `SELECT` injection entirely, and applying least-privilege database roles limits what metadata an application account can read.

### Question 4: Why is UNION-based injection only possible once you know the exact column count?

The SQL `UNION` operator merges rows from two or more `SELECT` queries into one combined result set. Every relational database enforces that all `SELECT` statements joined by `UNION` must return the exact same number of columns (with compatible types). If the appended `SELECT` has fewer or more columns than the original query, the database raises a column-count mismatch error and returns no combined output.

### Question 5: Why did you need a blind technique at all in Stage 6, if UNION-based extraction was eventually possible in Stage 7?

In production web applications, query output and database errors are frequently hidden from the HTTP response, such as in login checks, search filters, or pages that only show whether a record exists. When query rows are not printed back to the page, UNION-based output cannot be seen directly. Blind boolean-based testing checks whether a true condition produces a different application response than a false condition, proving that SQL injection is still exploitable even when verbose errors and direct result output are suppressed. Practicing blind extraction before UNION extraction shows why hiding database errors is not an effective mitigation compared to prepared statements.

### Question 6: What hashing algorithm does DVWA use for passwords, and what makes it weak?

DVWA stores user passwords as unsalted MD5 hashes (128-bit digests displayed as 32 hexadecimal characters). MD5 is weak for password storage for three reasons:

1. **Speed:** MD5 was designed to hash data quickly, so modern CPUs and GPUs can test billions of candidate passwords per second offline.
2. **No per-user salt:** Identical passwords always produce the exact same MD5 digest, exposing passwords to precomputed lookup tables (rainbow tables) and allowing attackers to spot reused passwords immediately.
3. **Cryptographic obsolescence:** MD5 has known practical collision weaknesses and is deprecated for security-sensitive uses.

Modern authentication systems avoid these flaws by using salted, slow, memory-hard password hashing algorithms such as Argon2id, scrypt, or bcrypt.

---

## 6. Conclusion

Parts A and B of the Automated Software Testing Lab Project were implemented, executed, and verified with genuine test runs and captured evidence:

- In Part A, the Java 17 Shopping Cart (`shop.Cart`) and Cucumber 7 / JUnit 5 BDD suite passed 19/19 scenarios across `mvn clean test` and all four tag filter commands (`@smoke`, `@regression`, `@negative`, and `not @negative`). Pre-implementation undefined-step snippets, passing CLI runs, tag runs, and generated HTML/JSON reports were all recorded.
- In Part B, the Cypress 13 suite passed 13/13 tests across 6 separate spec files targeting `https://www.saucedemo.com` (6 functional tests in Task 1 and 7 assertion, negative-check, alias, hook, and custom-command tests in Task 2), supported by CLI logs and Cypress browser screenshots.
- In Part C, conceptual answers to all six security questions were documented, and all eight hands-on DVWA High-security exploitation stages were executed live in the local DVWA lab and are marked `[STATUS: COMPLETED]` in Section 4, with supporting screenshots (Figures 13–26): access mapping, injectability confirmation, column-count discovery, DBMS/database identification, schema enumeration, blind boolean extraction, full UNION-based credential dump, and offline cracking of two password hashes.

---

## 7. References

1. Cucumber Open Documentation (Cucumber-JVM 7, Gherkin, Expressions, Data Tables, Hooks, Tags, PicoContainer): https://cucumber.io/docs/cucumber/
2. JUnit 5 User Guide (JUnit Platform Suite Engine): https://junit.org/junit5/docs/current/user-guide/
3. Apache Maven Documentation (Surefire Plugin and POM Reference): https://maven.apache.org/surefire/maven-surefire-plugin/
4. Cypress 13 Documentation (Assertions, Aliases, Custom Commands, Configuration, CLI): https://docs.cypress.io/
5. Sauce Labs Swag Labs Demo Application (Target SUT for Part B): https://www.saucedemo.com/
6. MySQL 8.0 Reference Manual: Comments Syntax (`--` and `#`): https://dev.mysql.com/doc/refman/8.0/en/comments.html
7. MySQL 8.0 Reference Manual: `INFORMATION_SCHEMA` Tables: https://dev.mysql.com/doc/refman/8.0/en/information-schema.html
8. OWASP SQL Injection Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html
9. OWASP Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

---

## 8. Appendix: Requirement Verification Checklist

| Area | Requirement | Status | Notes / Evidence |
| --- | --- | --- | --- |
| Part A | 1A Maven setup, Cucumber 7, JUnit 5 `@Suite` runner, README | Completed | `part-a-cucumber/pom.xml`, `RunCucumberTest.java`, `part-a-cucumber/README.md` |
| Part A | 1B `cart.feature` with >=6 scenarios using Given/When/Then/And/But | Completed | 12 scenarios + 7-row Scenario Outline (19 runs) |
| Part A | 1C Undefined-step screenshot before coding + step defs reusing >=8 steps | Completed | Figure 2 (`01-undefined-step-snippets.png`), 12 reused steps |
| Part A | 1D `shop.Cart` implementation (no business logic in steps) | Completed | `src/main/java/shop/Cart.java` |
| Part A | 1E 3 negative scenarios (qty 0, 11th unit, removed item absent) | Completed | `@negative` scenarios in `cart.feature` |
| Part A | 2A `Background` + `Scenario Outline` (>=6 rows, discounts & $50 shipping) | Completed | 7-row Scenario Outline in `cart.feature` |
| Part A | 2B `DataTable` step read with `asMaps()` | Completed | `CartSteps.theCustomerAddsTheseItems` |
| Part A | 2C Custom `@ParameterType` used in >=2 steps | Completed | `{money}` in `ParameterTypes.java` used in 3 steps |
| Part A | 2D `@Before`, `@After`, `@AfterStep` failure hook | Completed | `CartHooks.java` |
| Part A | 2E Tags `@smoke`, `@regression`, `@negative`, Maven commands, `junit-platform.properties` | Completed | Figures 4-5, all 4 tag commands verified |
| Part A | 2F HTML & JSON reports configured and HTML report included | Completed | `part-a-cucumber/reports/cucumber.html`, Figure 6 |
| Part A | 2G PicoContainer shared `CartWorld` + all 3 error rules | Completed | `CartWorld.java` injected into 3 classes |
| Part B | Task 1: 6 tests (3 login, 2 navigation, 1 form) using `visit/get/should` | Completed | `cypress/e2e/task1/*.cy.js`, Figures 7, 8, 10, 11 |
| Part B | Task 2: Separate files, 3 assertions, negative assertion, alias, custom command, `beforeEach`, README + 4-6 sentence paragraph | Completed | `cypress/e2e/task2/*.cy.js`, `commands.js`, `part-b-cypress/README.md`, Figures 7, 9, 12 |
| General | Browser screenshots (PFP-less headless Chrome and Cypress captures) | Completed | Figures 1, 6, 10, 11, 12 (no browser profile avatar) |
| Part C | Stages 1-8 practical DVWA High-security SQLi execution, queries, dump, cracking, screenshots | Completed | All 8 stages executed live in local DVWA High security; see Section 4 and Figures 13-26 |
| Part C | 6 assignment questions | Completed | Conceptual answers in Section 5; Q2 confirmed `-- -` works in practice (Stages 3-7) |
| Submission | Push repository to student's GitHub remote | Completed | Published at https://github.com/DanialWajid/ast-lab-project-sp23-bse-b-092 |
