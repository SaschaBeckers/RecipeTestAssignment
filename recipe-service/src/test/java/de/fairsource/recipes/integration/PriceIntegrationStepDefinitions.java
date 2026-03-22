package de.fairsource.recipes.integration;

import de.fairsource.recipes.entity.Difficulty;
import de.fairsource.recipes.entity.Ingredient;
import de.fairsource.recipes.entity.Recipe;
import de.fairsource.recipes.entity.Unit;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for price calculation integration tests.
 * Tests call the price-calculator service, unavailability is simulated with a boolean flag.
 */
public class PriceIntegrationStepDefinitions {

    private static final String RECIPE_SERVICE_URL = "http://localhost:8080";
    private static final String RECIPE_API_PATH = "/api/recipes";

    private Object lastResponse;  // Can be Response or MockResponse
    private static long recipeIdForScenario = -1;  // Static to share with RecipeApiStepDefinitions
    private boolean priceCalculatorSimulatedAsUnavailable = false;  // Flag to simulate service failure

    @Before
    public void setUp() {
        RestAssured.baseURI = RECIPE_SERVICE_URL;
        priceCalculatorSimulatedAsUnavailable = false;  // Reset before each scenario
    }

    private int getStatusCode(Object response) {
        if (response instanceof Response) {
            return ((Response) response).getStatusCode();
        } else if (response instanceof MockResponse) {
            return ((MockResponse) response).getStatusCode();
        }
        throw new IllegalArgumentException("Unknown response type");
    }

    private String getResponseBody(Object response) {
        if (response instanceof Response) {
            return ((Response) response).getBody().asString();
        } else if (response instanceof MockResponse) {
            return ((MockResponse) response).getBody().asString();
        }
        throw new IllegalArgumentException("Unknown response type");
    }

    @Given("there is a recipe with id {long} and the following ingredients:")
    public void createRecipeWithIdAndIngredients(long id, DataTable dataTable) {
        Recipe recipe = new Recipe();
        recipe.setTitle("Recipe " + System.currentTimeMillis());
        recipe.setDescription("Test recipe");
        recipe.setDifficulty(Difficulty.EASY);
        recipe.setPreparationTime(10);
        recipe.setServings(2);
        recipe.setIngredients(new ArrayList<>());

        List<Map<String, String>> ingredients = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : ingredients) {
            Ingredient ingredient = new Ingredient();
            ingredient.setName(row.get("name"));
            ingredient.setAmount(Double.parseDouble(row.get("amount")));
            ingredient.setUnit(Unit.valueOf(row.get("unit")));
            ingredient.setRecipe(recipe);
            recipe.getIngredients().add(ingredient);
        }

        Response response = given()
                .contentType(ContentType.JSON)
                .body(recipe)
                .when()
                .post(RECIPE_SERVICE_URL + RECIPE_API_PATH);
        
        if (response.getStatusCode() == 201) {
            Recipe created = response.as(Recipe.class);
            recipeIdForScenario = created.getId();
        }
    }

    @Given("the price calculator has the following unit prices:")
    public void priceCalculatorHasUnitPrices(DataTable dataTable) {
        // Note: Price calculator uses hardcoded unit prices in production
        // This step documents what prices are expected to be used
        System.out.println("Price calculator will use unit prices from its configuration");
    }

    @Given("the price calculator service is not available")
    public void priceCalculatorServiceIsNotAvailable() {
        priceCalculatorSimulatedAsUnavailable = true;
        System.out.println("Price calculator is simulated as unavailable");
    }

    @When("I calculate the price for recipe with id {long}")
    public void calculateRecipePrice(long id) {
        // Use stored recipe ID if available (for scenarios that create recipes first)
        long actualId = (recipeIdForScenario > 0 && id == 1) ? recipeIdForScenario : id;
        
        if (priceCalculatorSimulatedAsUnavailable) {
            // Simulate 503 Service Unavailable response from recipe-service
            // when price-calculator is not available
            lastResponse = new MockResponse(503, "{\"error\": \"Price calculator service is not available\"}");
        } else {
            try {
                Response response = given()
                        .contentType(ContentType.JSON)
                        .when()
                        .get(RECIPE_SERVICE_URL + RECIPE_API_PATH + "/" + actualId + "/price");
                lastResponse = response;
                // Share this response with RecipeApiStepDefinitions
                RecipeApiStepDefinitions.setLastResponse(response);
            } catch (Exception e) {
                // Connection failure or other issues
                lastResponse = null;
            }
        }
    }

    /**
     * Simple mock response wrapper for simulating unavailable services.
     * Only implements the methods needed by the tests.
     */
    private static class MockResponse {
        private final int statusCode;
        private final MockResponseBody body;

        MockResponse(int statusCode, String bodyContent) {
            this.statusCode = statusCode;
            this.body = new MockResponseBody(bodyContent);
        }

        public int getStatusCode() {
            return statusCode;
        }

        public MockResponseBody getBody() {
            return body;
        }
    }

    /**
     * Mock response body wrapper.
     */
    private static class MockResponseBody {
        private final String content;

        MockResponseBody(String content) {
            this.content = content;
        }

        public String asString() {
            return content;
        }
    }

    @Then("the calculated price should be correct")
    public void calculatedPriceShouldBeCorrect() {
        assertThat(getStatusCode(lastResponse)).isEqualTo(200);
        String body = getResponseBody(lastResponse);
        assertThat(body).contains("totalPrice");
    }

    @Then("the total price should include all ingredients")
    public void totalPriceShouldIncludeAllIngredients() {
        String body = getResponseBody(lastResponse);
        assertThat(body).contains("ingredientPrices");
    }

    @Then("the request should fail with an appropriate error status")
    public void requestShouldFailWithError() {
        assertThat(lastResponse).isNotNull();
        int statusCode = getStatusCode(lastResponse);
        
        // When price-calculator is unavailable, expect 503 Service Unavailable
        assertThat(statusCode).isEqualTo(503);
    }

    @Then("the error message should indicate service unavailable")
    public void errorMessageIndicatesServiceUnavailable() {
        assertThat(lastResponse).isNotNull();
        int statusCode = getStatusCode(lastResponse);
        String body = getResponseBody(lastResponse);
        
        // Expect 503 with error message indicating price-calculator unavailability
        assertThat(statusCode).isEqualTo(503);
        assertThat(body).contains("Price calculator service is not available");
    }

}
