package shop.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.support.CartWorld;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CartSteps {

    private final CartWorld world;

    public CartSteps(CartWorld world) {
        this.world = world;
    }

    @Given("the customer has an empty shopping cart")
    public void theCustomerHasAnEmptyShoppingCart() {
        world.reset();
    }

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int quantity, String itemName) {
        world.clearError();
        world.getCart().addItem(itemName, quantity);
    }

    @When("the customer tries to add {int} {string} to the cart")
    public void theCustomerTriesToAddToTheCart(int quantity, String itemName) {
        world.clearError();
        try {
            world.getCart().addItem(itemName, quantity);
        } catch (IllegalArgumentException ex) {
            world.setLastError(ex);
        }
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable dataTable) {
        world.clearError();
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item").trim();
            int quantity = Integer.parseInt(row.get("quantity").trim());
            world.getCart().addItem(item, quantity);
        }
    }

    @When("the customer adds the item list {string}")
    public void theCustomerAddsTheItemList(String itemList) {
        world.clearError();
        String[] entries = itemList.split(",");
        for (String entry : entries) {
            String[] parts = entry.trim().split(":");
            String item = parts[0].trim();
            int quantity = Integer.parseInt(parts[1].trim());
            world.getCart().addItem(item, quantity);
        }
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String itemName) {
        world.clearError();
        world.getCart().removeItem(itemName);
    }

    @Then("the cart should contain {int} of {string}")
    public void theCartShouldContainOf(int expectedQuantity, String itemName) {
        assertEquals(expectedQuantity, world.getCart().getQuantity(itemName));
    }

    @Then("the cart should be empty")
    public void theCartShouldBeEmpty() {
        assertTrue(world.getCart().isEmpty(), "Expected cart to be empty");
    }

    @Then("{string} should not be in the cart")
    public void shouldNotBeInTheCart(String itemName) {
        assertFalse(world.getCart().containsItem(itemName),
                "Expected item '" + itemName + "' not to appear in the cart");
    }
}
