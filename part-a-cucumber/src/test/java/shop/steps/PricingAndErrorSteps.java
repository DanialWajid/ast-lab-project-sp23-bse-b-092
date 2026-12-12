package shop.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.support.CartWorld;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PricingAndErrorSteps {

    private final CartWorld world;

    public PricingAndErrorSteps(CartWorld world) {
        this.world = world;
    }

    @When("the customer applies discount code {string}")
    public void theCustomerAppliesDiscountCode(String code) {
        world.clearError();
        world.getCart().applyDiscountCode(code);
    }

    @When("the customer tries to apply discount code {string}")
    public void theCustomerTriesToApplyDiscountCode(String code) {
        world.clearError();
        try {
            world.getCart().applyDiscountCode(code);
        } catch (IllegalArgumentException ex) {
            world.setLastError(ex);
        }
    }

    @When("the customer attempts discount code {string}")
    public void theCustomerAttemptsDiscountCode(String code) {
        world.clearError();
        if ("NONE".equalsIgnoreCase(code)) {
            return;
        }
        try {
            world.getCart().applyDiscountCode(code);
        } catch (IllegalArgumentException ex) {
            world.setLastError(ex);
        }
    }

    @Then("the cart subtotal should be {money}")
    public void theCartSubtotalShouldBe(BigDecimal expectedSubtotal) {
        assertEquals(expectedSubtotal, world.getCart().getSubtotal());
    }

    @Then("the shipping cost should be {money}")
    public void theShippingCostShouldBe(BigDecimal expectedShipping) {
        assertEquals(expectedShipping, world.getCart().getShippingCost());
    }

    @Then("the cart total should be {money}")
    public void theCartTotalShouldBe(BigDecimal expectedTotal) {
        assertEquals(expectedTotal, world.getCart().getTotal());
    }

    @Then("the discount percentage applied should be {double}%")
    public void theDiscountPercentageAppliedShouldBe(double expectedPercent) {
        assertEquals(expectedPercent, world.getCart().getDiscountPercentage(), 0.001);
    }

    @Then("the cart should reject the action with error {string}")
    public void theCartShouldRejectTheActionWithError(String expectedMessage) {
        assertNotNull(world.getLastError(), "Expected an exception to be caught, but none occurred");
        assertEquals(expectedMessage, world.getLastError().getMessage());
    }

    @Then("the expected error status should be {string}")
    public void theExpectedErrorStatusShouldBe(String expectedError) {
        if ("none".equalsIgnoreCase(expectedError)) {
            assertNull(world.getLastError(), "Expected no error, but got: "
                    + (world.getLastError() == null ? "" : world.getLastError().getMessage()));
        } else {
            assertNotNull(world.getLastError(), "Expected error '" + expectedError + "', but none occurred");
            assertEquals(expectedError, world.getLastError().getMessage());
        }
    }
}
