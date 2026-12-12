// Reusable custom command for Task 2: fills credentials and submits login form
Cypress.Commands.add("login", (username, password) => {
  cy.get("#user-name").clear().type(username);
  cy.get("#password").clear().type(password);
  cy.get("#login-button").click();
});
