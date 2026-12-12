describe("Task 1 - Navigation Functional Tests (SauceDemo)", () => {
  it("Navigation Test 1: Clicking a sidebar menu link opens the expected page and heading", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();

    // Open a product details page first, then use the navigation menu link to return to All Items
    cy.get("#item_4_title_link").click();
    cy.url().should("include", "/inventory-item.html");

    cy.get("#react-burger-menu-btn").click();
    cy.get("#inventory_sidebar_link").should("be.visible").click();

    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("be.visible").and("have.text", "Products");
  });

  it("Navigation Test 2: Visiting two different pages in sequence shows each page's heading", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();

    // Page 1: Product detail page
    cy.get("#item_4_title_link").click();
    cy.url().should("include", "/inventory-item.html");
    cy.get('[data-test="inventory-item-name"]')
      .should("be.visible")
      .and("have.text", "Sauce Labs Backpack");

    // Page 2: Shopping cart page
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");
    cy.get(".title").should("be.visible").and("have.text", "Your Cart");
  });
});
