describe("Task 2 - Reusable Custom Command (cy.login)", () => {
  beforeEach(() => {
    cy.visit("/");
  });

  it("Logs in cleanly with standard_user via the custom cy.login() command", () => {
    cy.login("standard_user", "secret_sauce");

    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("be.visible").and("have.text", "Products");
    cy.screenshot("task2-custom-command-login");
  });

  it("Reuses cy.login() to verify locked_out_user receives the lockout error", () => {
    cy.login("locked_out_user", "secret_sauce");

    cy.get('[data-test="error"]')
      .should("be.visible")
      .and("contain.text", "Sorry, this user has been locked out.");
  });
});
