# Part B: Cypress Functional and End-to-End Testing

This project contains the Cypress 13 end-to-end test suite targeting `https://www.saucedemo.com`. Task 1 and Task 2 specs are stored in separate subdirectories under `cypress/e2e/` so each part can be reviewed and executed independently.

## Prerequisites

- Node.js 18 or newer (verified with Node v25.9.0)
- npm (bundled with Node.js)

## Setup

Install project dependencies and the Cypress binary:

```bash
npm install
npx cypress install
```

## Project Structure

- `cypress.config.js`: Base URL (`https://www.saucedemo.com`), viewport size (`1280x800`), `chromeWebSecurity: false`, and `blockHosts: ["*backtrace.io"]`
- `cypress/support/commands.js`: Custom `cy.login(username, password)` command used in Task 2
- `cypress/e2e/task1/`: Task 1 UI Functional Test Suite (6 tests)
  - `login.cy.js`: Valid login, invalid password error, empty fields validation
  - `navigation.cy.js`: Sidebar menu navigation (`All Items`) and sequential two-page navigation (product detail page then cart page)
  - `form.cy.js`: Full checkout form submission and confirmation check
- `cypress/e2e/task2/`: Task 2 Assertions, Aliases, Hooks, and Custom Commands (7 tests)
  - `assertions.cy.js`: Three tests using `be.visible`, `have.text`, and `have.attr` on three separate elements with a `beforeEach()` hook
  - `negative-and-alias.cy.js`: Negative assertions (`not.exist` and `not.be.visible`) and element aliasing (`cy.get(...).as('usernameInput')` reused via `cy.get('@usernameInput')`)
  - `custom-command.cy.js`: Tests invoking `cy.login()` for `standard_user` and `locked_out_user`

## Running the Tests

Run all 6 spec files (13 tests total) in headless mode:

```bash
npm run cy:run
```

Run Task 1 specs only (6 tests):

```bash
npm run cy:run:task1
```

Run Task 2 specs only (7 tests):

```bash
npm run cy:run:task2
```

Open the interactive Cypress Test Runner in a browser:

```bash
npm run cy:open
```

## Difficulty Encountered and Solution

During the initial headless test run against `https://www.saucedemo.com`, Cypress failed to start the suite because its pre-flight `baseUrl` check timed out while trying to verify the remote server. Enabling Cypress network debug logs (`DEBUG=cypress:server:ensure-url,cypress:network:connect`) showed that the site itself resolved and responded normally, while SauceDemo's frontend also issued background telemetry requests to `events.backtrace.io` during page loads. To keep page loads predictable and prevent third-party telemetry calls from stalling test execution, I added `blockHosts: ["*backtrace.io"]`, `chromeWebSecurity: false`, and a 45-second `pageLoadTimeout` in `cypress.config.js`. After applying that configuration change, the full six-spec suite ran consistently with all 13 tests passing in 16 seconds. This experience taught me to inspect Cypress network debug output before assuming that a test selector or assertion is broken.
