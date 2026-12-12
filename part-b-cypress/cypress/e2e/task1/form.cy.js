describe("Task 1 - Checkout Form Submission Test (SauceDemo)", () => {
  it("Form Test 1: Submitting the checkout information form completes the order", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();

    cy.get('[data-test="add-to-cart-sauce-labs-backpack"]').click();
    cy.get(".shopping_cart_link").click();
    cy.get("#checkout").click();

    cy.url().should("include", "/checkout-step-one.html");
    cy.get("#first-name").type("Danial");
    cy.get("#last-name").type("Wajid");
    cy.get("#postal-code").type("54000");
    cy.get("#continue").click();

    cy.url().should("include", "/checkout-step-two.html");
    cy.get(".title").should("have.text", "Checkout: Overview");
    cy.get("#finish").click();

    cy.url().should("include", "/checkout-complete.html");
    cy.get(".complete-header")
      .should("be.visible")
      .and("have.text", "Thank you for your order!");
    cy.screenshot("task1-checkout-complete");
  });
});
