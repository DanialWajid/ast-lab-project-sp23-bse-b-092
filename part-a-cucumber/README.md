# Part A: Shopping Cart BDD Suite (Cucumber 7, JUnit 5, Maven)

This Maven project implements the Shopping Cart system under test (`shop.Cart`) and its Cucumber 7 behaviour-driven test suite on Java 17 and JUnit 5.

## Prerequisites

- Java 17 or newer (verified with OpenJDK 17.0.20)
- Apache Maven 3.6.3 or newer

## Project Layout

- `pom.xml`: Maven build configuration with `cucumber-java`, `cucumber-junit-platform-engine`, `cucumber-picocontainer`, `junit-platform-suite`, and `junit-jupiter`
- `src/main/java/shop/Cart.java`: Shopping cart business rules (catalogue prices, quantity bounds, `SAVE10`/`SAVE20` discounts, $5/$0 shipping threshold)
- `src/test/resources/features/cart.feature`: Feature specification containing 12 scenarios and a 7-row Scenario Outline (19 total test executions)
- `src/test/resources/junit-platform.properties`: Default Cucumber glue, snippet style, and HTML/JSON report plugins
- `src/test/java/shop/runner/RunCucumberTest.java`: JUnit 5 `@Suite` runner targeting `@IncludeEngines("cucumber")` and `features`
- `src/test/java/shop/support/CartWorld.java`: Shared scenario state injected into step classes and hooks by PicoContainer
- `src/test/java/shop/support/ParameterTypes.java`: Custom `{money}` `@ParameterType` converting strings such as `$54.50` into `BigDecimal`
- `src/test/java/shop/hooks/CartHooks.java`: `@Before`, `@After`, and `@AfterStep` failure-diagnostic hooks
- `src/test/java/shop/steps/CartSteps.java`: Cart item management and DataTable steps
- `src/test/java/shop/steps/PricingAndErrorSteps.java`: Discount, shipping, total, and expected-error assertion steps
- `reports/cucumber.html` and `reports/cucumber.json`: Saved copies of the generated Cucumber reports from the full 19-scenario run

## Running the Suite

Run all 19 scenarios:

```bash
mvn clean test
```

## Tag Filtering Commands

Run smoke tests only (4 scenarios):

```bash
mvn test -Dcucumber.filter.tags="@smoke"
```

Run regression tests only (11 scenarios, including the 7 Scenario Outline rows):

```bash
mvn test -Dcucumber.filter.tags="@regression"
```

Run negative tests only (4 scenarios):

```bash
mvn test -Dcucumber.filter.tags="@negative"
```

Exclude negative tests (15 scenarios):

```bash
mvn test -Dcucumber.filter.tags="not @negative"
```

## Reports

After running `mvn test`, Cucumber writes reports to:

- `target/cucumber-reports/cucumber.html`
- `target/cucumber-reports/cucumber.json`

A verified snapshot from the full passing run is committed under `reports/cucumber.html` and `reports/cucumber.json`.
