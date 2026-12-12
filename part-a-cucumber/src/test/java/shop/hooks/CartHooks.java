package shop.hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.support.CartWorld;

import java.nio.charset.StandardCharsets;

public class CartHooks {

    private final CartWorld world;

    public CartHooks(CartWorld world) {
        this.world = world;
    }

    @Before
    public void setUpFreshCart() {
        world.reset();
    }

    @AfterStep
    public void reportFailureDetails(Scenario scenario) {
        if (scenario.isFailed()) {
            String errorText = world.getLastError() == null ? "none" : world.getLastError().getMessage();
            String message = String.format(
                    "Step failed in scenario '%s' | subtotal=$%s | total=$%s | lastError=%s",
                    scenario.getName(),
                    world.getCart().getSubtotal(),
                    world.getCart().getTotal(),
                    errorText
            );
            System.err.println(message);
            scenario.log(message);
            scenario.attach(message.getBytes(StandardCharsets.UTF_8), "text/plain", "Failure Diagnostics");
        }
    }

    @After
    public void cleanUpCart() {
        world.getCart().clear();
        world.clearError();
    }
}
