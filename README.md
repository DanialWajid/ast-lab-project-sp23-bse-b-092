# CSE482 Automated Software Testing Lab Project

- **University:** COMSATS University Islamabad, Lahore Campus
- **Department:** Department of Computer Sciences
- **Course:** CSE482 Automated Software Testing (3 Credit Hours)
- **Instructor:** Ms. Yella Mehroze
- **Student:** Danial Wajid (`SP23-BSE-B-092`), Section B, 8th Semester (SP23-BSE)
- **GitHub Repository:** https://github.com/DanialWajid/ast-lab-project-sp23-bse-b-092
- **Walkthrough Videos (Google Drive):** https://drive.google.com/drive/folders/1iMNR7T8cCILk7xjYmCarRsFNGCQRHvZK

## Repository Structure

```text
Lab_Project/
├── README.md
├── part-a-cucumber/          # Java 17, Maven, Cucumber 7, JUnit 5, PicoContainer BDD suite
│   ├── pom.xml
│   ├── README.md
│   ├── src/
│   └── reports/              # Saved cucumber.html and cucumber.json from full 19/19 passing run
├── part-b-cypress/           # Cypress 13 E2E suite targeting https://www.saucedemo.com
│   ├── package.json
│   ├── cypress.config.js
│   ├── README.md
│   └── cypress/
│       ├── e2e/task1/        # Task 1 functional tests (6 tests across 3 specs)
│       ├── e2e/task2/        # Task 2 assertions, aliases, hooks, custom command (7 tests across 3 specs)
│       └── support/          # commands.js (cy.login) and e2e.js
├── part-c-dvwa/              # Part C DVWA High-security SQLi documentation and defensive notes
│   └── README.md
├── screenshots/
│   ├── 00-github-repository.png
│   ├── part-a/               # 6 captured Part A screenshots (undefined snippets, pass, tags, HTML report)
│   ├── part-b/               # 6 captured Part B screenshots (CLI runs and Cypress browser captures)
│   └── part-c/               # 14 captured Part C screenshots (DVWA High-security Stages 1-8 & CrackStation)
└── reports/
    ├── Lab_Project_Report_SP23-BSE-B-092.md
    ├── Lab_Project_Report_SP23-BSE-B-092.docx
    └── Lab_Project_Report_SP23-BSE-B-092.pdf
```

## Quick Run Commands

### Part A: Cucumber BDD (Java 17 + Maven)

```bash
cd part-a-cucumber
mvn clean test
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@regression"
mvn test -Dcucumber.filter.tags="@negative"
mvn test -Dcucumber.filter.tags="not @negative"
```

Verified result: 19/19 scenarios passing (`@smoke`: 4, `@regression`: 11, `@negative`: 4, `not @negative`: 15).

### Part B: Cypress E2E Testing

```bash
cd part-b-cypress
npm install
npx cypress install
npm run cy:run
npm run cy:run:task1
npm run cy:run:task2
```

Verified result: 6/6 spec files and 13/13 tests passing (Task 1: 6 tests, Task 2: 7 tests).

### Part C: DVWA SQL Injection (High Security)

Stages 1 through 8 were executed live against a local DVWA instance (`http://localhost:8080`, `vulnerables/web-dvwa`) set to High security, and all six assignment questions are answered and verified in `reports/Lab_Project_Report_SP23-BSE-B-092.md` and `part-c-dvwa/README.md`, with 14 screenshots saved in `screenshots/part-c/`.

## Requirement Verification Checklist

| Requirement | Status | Evidence |
| --- | --- | --- |
| Part A 1A: Maven setup, Cucumber 7, JUnit 5 `@Suite` runner, README | Completed | `part-a-cucumber/pom.xml`, `RunCucumberTest.java`, `part-a-cucumber/README.md` |
| Part A 1B: `cart.feature` with >=6 scenarios using Given/When/Then/And/But | Completed | `cart.feature` (12 scenarios + 7-row Scenario Outline = 19 runs) |
| Part A 1C: Pre-coding `mvn test` undefined-step screenshot + step definitions reusing >=8 steps | Completed | `screenshots/part-a/01-undefined-step-snippets.png`, `CartSteps.java`, `PricingAndErrorSteps.java` |
| Part A 1D: `shop.Cart` implementation without business logic in step classes | Completed | `src/main/java/shop/Cart.java` |
| Part A 1E: 3 negative scenarios (qty 0, 11th unit, removed item absent) | Completed | `cart.feature` (`@negative` scenarios) |
| Part A 2A: `Background` + `Scenario Outline` (>=6 rows covering SAVE10, SAVE20 at $99/$100, invalid code, $50 shipping boundary) | Completed | `cart.feature` (7-row Scenario Outline) |
| Part A 2B: `DataTable` step parsed with `asMaps()` | Completed | `CartSteps.theCustomerAddsTheseItems` |
| Part A 2C: Custom `@ParameterType` used in >=2 steps | Completed | `ParameterTypes.money` (`{money}`) used in 3 steps |
| Part A 2D: `@Before`, `@After`, and `@AfterStep` failure diagnostic hook | Completed | `CartHooks.java` |
| Part A 2E: `@smoke`, `@regression`, `@negative` tags, Maven filter commands, `junit-platform.properties` | Completed | `junit-platform.properties`, `03-tag-run-smoke.png`, `04-tag-run-not-negative.png` |
| Part A 2F: HTML and JSON reports configured and HTML report included | Completed | `part-a-cucumber/reports/cucumber.html`, `cucumber.json`, `05-cucumber-html-report.png` |
| Part A 2G: `cucumber-picocontainer` shared `CartWorld` + all 3 error rules tested | Completed | `CartWorld.java`, `CartSteps.java`, `PricingAndErrorSteps.java` |
| Part B Task 1: 6 UI tests (3 login, 2 navigation, 1 form) using `visit/get/should` | Completed | `cypress/e2e/task1/*.cy.js`, `02-task1-terminal-passing.png`, browser captures |
| Part B Task 2: Separate files, 3 assertion types, negative assertion, alias, custom command, `beforeEach`, README + 4-6 sentence paragraph | Completed | `cypress/e2e/task2/*.cy.js`, `commands.js`, `part-b-cypress/README.md`, `03-task2-terminal-passing.png` |
| Browser screenshots (PFP-less headless Chrome and Cypress captures) | Completed | `00-github-repository.png`, `06-cucumber-html-report-expanded.png`, `04-06` Cypress browser captures |
| Part C Stages 1-8: Local DVWA High-security SQLi execution, queries, hash dump, hash cracking, screenshots | Completed | `screenshots/part-c/01-*.png`–`14-*.png`, `part-c-dvwa/README.md`, Section 4 of report |
| Part C Questions 1-6 | Completed | Conceptual answers in Section 5; Q2 confirmed `-- -` works in practice (Stage 2, Figures 16-17) |
| GitHub repository push | Completed | Published at https://github.com/DanialWajid/ast-lab-project-sp23-bse-b-092 |
