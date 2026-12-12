describe("Task 1 - Login Functional Tests (SauceDemo)", () => {
  it("Login Test 1: Valid credentials redirect to the Products inventory page", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();

    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("be.visible").and("have.text", "Products");
    cy.screenshot("task1-login-success");
  });

  it("Login Test 2: Incorrect password displays an authentication error message", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("wrong_password_123");
    cy.get("#login-button").click();

    cy.get('[data-test="error"]')
      .should("be.visible")
      .and("contain.text", "Username and password do not match any user in this service");
  });

  it("Login Test 3: Empty username and password show a validation message", () => {
    cy.visit("/");
    cy.get("#login-button").click();

    cy.get('[data-test="error"]')
      .should("be.visible")
      .and("contain.text", "Username is required");
  });
});
