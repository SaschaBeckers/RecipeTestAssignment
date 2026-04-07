package de.fairsource.recipes.integration;

import de.fairsource.recipes.entity.Difficulty;
import de.fairsource.recipes.entity.Ingredient;
import de.fairsource.recipes.entity.Recipe;
import de.fairsource.recipes.entity.Unit;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for price calculation integration tests.
 */
public class PriceIntegrationStepDefinitions {

    private static final String RECIPE_SERVICE_URL = "http://localhost:8080";
    private static final String RECIPE_API_PATH = "/api/recipes";

    private Response lastResponse;
    private static long recipeIdForScenario = -1;

    @Before
    public void setUp() {
        RestAssured.baseURI = RECIPE_SERVICE_URL;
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

    @Given("the price calculator service is not available")
    public void priceCalculatorServiceIsNotAvailable() throws Exception {
        runDockerCompose("stop", "price-calculator");
    }

    @After("@service-isolation")
    public void restartPriceCalculator() throws Exception {
        runDockerCompose("start", "price-calculator");
        waitForPriceCalculatorReady();
    }

    private void runDockerCompose(String... subcommand) throws Exception {
        List<String> cmd = new ArrayList<>(List.of("docker", "compose"));
        cmd.addAll(Arrays.asList(subcommand));
        boolean exit = new ProcessBuilder(cmd)
                .directory(Paths.get(System.getProperty("user.dir")).getParent().toFile())
                .start()
                .waitFor(30, TimeUnit.SECONDS);
        assertThat(exit).as("docker compose " + String.join(" ", subcommand)).isTrue();
    }

    private void waitForPriceCalculatorReady() throws InterruptedException {
        for (int i = 0; i < 30; i++) {
            try {
                if (given().get("http://localhost:8082/q/health").getStatusCode() == 200) return;
            } catch (Exception ignored) {}
            Thread.sleep(1000);
        }
        throw new IllegalStateException("price-calculator did not become healthy within 30s");
    }

    @When("I calculate the price for recipe with id {long}")
    public void calculateRecipePrice(long id) {
        long actualId = (recipeIdForScenario > 0 && id == 1) ? recipeIdForScenario : id;
        lastResponse = given()
                .contentType(ContentType.JSON)
                .when()
                .get(RECIPE_SERVICE_URL + RECIPE_API_PATH + "/" + actualId + "/price");
        RecipeApiStepDefinitions.setLastResponse(lastResponse);
    }

    @Then("the calculated price should be correct")
    public void calculatedPriceShouldBeCorrect() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(200);
        // Eggs: 4×0.30=1.20, Butter: 10×0.012=0.12, Salt: 2×0.001≈0.00 → total 1.32
        assertThat(lastResponse.jsonPath().getDouble("totalPrice")).isEqualTo(1.32);
    }

    @Then("the total price should include all ingredients")
    public void totalPriceShouldIncludeAllIngredients() {
        assertThat(lastResponse.jsonPath().getList("ingredientPrices")).hasSize(3);
    }

    @Then("the request should fail with an appropriate error status")
    public void requestShouldFailWithError() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(503);
    }

    @Then("the error message should indicate service unavailable")
    public void errorMessageIndicatesServiceUnavailable() {
        assertThat(lastResponse.getBody().asString()).contains("Price calculator service is not available");
    }

}
