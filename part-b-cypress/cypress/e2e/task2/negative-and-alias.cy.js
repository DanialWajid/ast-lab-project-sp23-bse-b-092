describe("Task 2 - Negative Assertions and Element Aliases", () => {
  beforeEach(() => {
    cy.visit("/");
  });

  it("Negative Assertion: Error banner and cart badge do not exist before actions and menu is hidden", () => {
    cy.get('[data-test="error"]').should("not.exist");

    cy.login("standard_user", "secret_sauce");
    cy.url().should("include", "/inventory.html");
    cy.get(".shopping_cart_badge").should("not.exist");
    cy.get(".bm-menu-wrap").should("not.be.visible");
  });

  it("Alias Practice: Saves the username input as an alias and reuses it across actions", () => {
    cy.get("#user-name").as("usernameInput");

    cy.get("@usernameInput")
      .should("be.visible")
      .type("incorrect_user")
      .should("have.value", "incorrect_user");

    cy.get("@usernameInput")
      .clear()
      .type("standard_user")
      .should("have.value", "standard_user");

    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();
    cy.url().should("include", "/inventory.html");
  });
});
