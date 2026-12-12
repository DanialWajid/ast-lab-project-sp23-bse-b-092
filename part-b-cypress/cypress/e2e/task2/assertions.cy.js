describe("Task 2 - Assertion Practice and beforeEach Hook", () => {
  beforeEach(() => {
    cy.visit("/");
  });

  it("Assertion 1 (be.visible): Verifies the Swag Labs branding logo is visible", () => {
    cy.get(".login_logo").should("be.visible");
  });

  it("Assertion 2 (have.text): Verifies the accepted usernames heading text", () => {
    cy.get("#login_credentials h4").should("have.text", "Accepted usernames are:");
  });

  it("Assertion 3 (have.attr): Verifies the username input placeholder attribute", () => {
    cy.get("#user-name").should("have.attr", "placeholder", "Username");
  });
});
