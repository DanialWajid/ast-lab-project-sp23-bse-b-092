Feature: Shopping Cart Pricing, Discounts, and Shipping
  As a customer using the online store
  I want to manage items in my shopping cart and calculate totals accurately
  So that discounts, quantity limits, and shipping charges match catalogue rules

  Background:
    Given the customer has an empty shopping cart

  @smoke
  Scenario: Add a single item to the cart
    When the customer adds 1 "Pen" to the cart
    Then the cart should contain 1 of "Pen"
    And the cart subtotal should be $2.00
    And the shipping cost should be $5.00
    And the cart total should be $7.00

  @smoke
  Scenario: Add the same item twice to increase its quantity
    When the customer adds 2 "Notebook" to the cart
    And the customer adds 3 "Notebook" to the cart
    Then the cart should contain 5 of "Notebook"
    And the cart subtotal should be $25.00
    And the shipping cost should be $5.00
    And the cart total should be $30.00

  @smoke
  Scenario: Remove an item from the cart
    Given the customer adds 1 "Backpack" to the cart
    When the customer removes "Backpack" from the cart
    Then the cart should be empty
    And the cart total should be $0.00

  @smoke
  Scenario: Empty cart has a total of zero dollars
    Then the cart should be empty
    And the cart subtotal should be $0.00
    And the shipping cost should be $0.00
    And the cart total should be $0.00

  @regression
  Scenario: Calculate subtotal of mixed items using a data table
    When the customer adds these items:
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 3        |
      | Backpack | 1        |
    Then the cart subtotal should be $59.00
    And the shipping cost should be $0.00
    And the cart total should be $59.00

  @regression
  Scenario: Charge shipping when discounted subtotal is below fifty dollars
    When the customer adds 1 "Backpack" to the cart
    Then the cart subtotal should be $40.00
    And the shipping cost should be $5.00
    And the cart total should be $45.00

  @regression
  Scenario: Provide free shipping when discounted subtotal is fifty dollars or more
    When the customer adds 1 "Headphones" to the cart
    Then the cart subtotal should be $60.00
    And the shipping cost should be $0.00
    And the cart total should be $60.00

  @regression
  Scenario: Apply SAVE10 discount code to an order
    Given the customer adds 1 "Headphones" to the cart
    When the customer applies discount code "SAVE10"
    Then the discount percentage applied should be 10.0%
    And the cart subtotal should be $60.00
    And the shipping cost should be $0.00
    And the cart total should be $54.00

  @negative
  Scenario: Refuse adding an item with quantity zero
    When the customer tries to add 0 "Pen" to the cart
    Then the cart should reject the action with error "Quantity must be at least 1"
    But the cart should be empty

  @negative
  Scenario: Refuse adding an eleventh unit of the same item
    Given the customer adds 10 "Pen" to the cart
    When the customer tries to add 1 "Pen" to the cart
    Then the cart should reject the action with error "Cannot add more than 10 units of an item"
    But the cart should contain 10 of "Pen"

  @negative
  Scenario: Removed item must not appear in the cart
    Given the customer adds these items:
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 1        |
    When the customer removes "Pen" from the cart
    Then the cart should contain 1 of "Notebook"
    But "Pen" should not be in the cart

  @negative
  Scenario: Refuse an invalid discount code
    Given the customer adds 1 "Backpack" to the cart
    When the customer tries to apply discount code "BADCODE"
    Then the cart should reject the action with error "Invalid code"
    But the discount percentage applied should be 0.0%

  @regression
  Scenario Outline: Evaluate discount codes and the fifty-dollar shipping boundary
    When the customer adds the item list "<items>"
    And the customer attempts discount code "<code>"
    Then the expected error status should be "<expectedError>"
    And the shipping cost should be <expectedShipping>
    And the cart total should be <expectedTotal>

    Examples:
      | items                                | code    | expectedShipping | expectedTotal | expectedError |
      | Pen:5                                | SAVE10  | $5.00            | $14.00        | none          |
      | Backpack:1, Notebook:3               | SAVE10  | $5.00            | $54.50        | none          |
      | Headphones:1, Notebook:7, Pen:2      | SAVE20  | $0.00            | $99.00        | none          |
      | Headphones:1, Backpack:1             | SAVE20  | $0.00            | $80.00        | none          |
      | Backpack:1, Notebook:1, Pen:2        | NONE    | $5.00            | $54.00        | none          |
      | Backpack:1, Notebook:2               | NONE    | $0.00            | $50.00        | none          |
      | Headphones:1                         | EXPIRED | $0.00            | $60.00        | Invalid code  |
