package de.fairsource.recipes.integration;

import de.fairsource.recipes.entity.Difficulty;
import de.fairsource.recipes.entity.Ingredient;
import de.fairsource.recipes.entity.Recipe;
import de.fairsource.recipes.entity.Unit;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.get;
import static org.assertj.core.api.Assertions.assertThat;

public class RecipeApiStepDefinitions {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String API_PATH = "/api/recipes";

    private static Response lastResponse;  // Static to share between step definition classes
    private Recipe pendingRecipe;
    private Recipe updateRecipe;
    private long lastCreatedRecipeId;
    private static long recipeIdForScenario = -1;  // Static to share across step definitions
    private static long secondRecipeId = -1;  // Track second recipe for duplicate title test

    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.defaultParser = Parser.JSON;
    }

    // Helper method for PriceIntegrationStepDefinitions to share response
    public static void setLastResponse(Response response) {
        lastResponse = response;
    }

    // Background steps
    @Given("the recipe service is running")
    public void recipeServiceIsRunning() {
        // Health check
        Response healthResponse = get(BASE_URL + "/q/health");
        assertThat(healthResponse.getStatusCode()).isIn(200, 503);
    }

    @Given("the price calculator service is running")
    public void priceCalculatorIsRunning() {
        // Health check for price calculator
        Response healthResponse = get("http://localhost:8082/q/health");
        assertThat(healthResponse.getStatusCode()).isIn(200, 503);
    }

    @Given("the database is clean")
    public void databaseIsClean() {
        // Get all recipes and delete them
        Response allRecipes = given()
                .contentType(ContentType.JSON)
                .when()
                .get(BASE_URL + API_PATH);

        if (allRecipes.getStatusCode() == 200) {
            Recipe[] recipes = allRecipes.as(Recipe[].class);
            for (Recipe recipe : recipes) {
                given()
                        .contentType(ContentType.JSON)
                        .when()
                        .delete(BASE_URL + API_PATH + "/" + recipe.getId());
            }
        }
    }

    // Recipe creation steps
    @Given("I have a recipe with the following details:")
    public void createRecipeWithDetails(DataTable dataTable) {
        pendingRecipe = new Recipe();
        Map<String, String> data = dataTable.asMap(String.class, String.class);

        if (data.containsKey("title")) {
            pendingRecipe.setTitle(data.get("title"));
        }
        if (data.containsKey("description")) {
            pendingRecipe.setDescription(data.get("description"));
        }
        if (data.containsKey("difficulty")) {
            pendingRecipe.setDifficulty(Difficulty.valueOf(data.get("difficulty")));
        }
        if (data.containsKey("preparationTime")) {
            pendingRecipe.setPreparationTime(Integer.parseInt(data.get("preparationTime")));
        }
        if (data.containsKey("servings")) {
            pendingRecipe.setServings(Integer.parseInt(data.get("servings")));
        }

        pendingRecipe.setIngredients(new ArrayList<>());
    }

    @Given("the recipe has the following ingredients:")
    public void addIngredientsToRecipe(DataTable dataTable) {
        if (pendingRecipe == null) {
            pendingRecipe = new Recipe();
            pendingRecipe.setIngredients(new ArrayList<>());
        }

        List<Map<String, String>> ingredients = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : ingredients) {
            Ingredient ingredient = new Ingredient();
            ingredient.setName(row.get("name"));
            ingredient.setAmount(Double.parseDouble(row.get("amount")));
            ingredient.setUnit(Unit.valueOf(row.get("unit")));
            ingredient.setRecipe(pendingRecipe);
            pendingRecipe.getIngredients().add(ingredient);
        }
    }

    @Given("the recipe has empty ingredients")
    public void recipeHasEmptyIngredients() {
        if (pendingRecipe == null) {
            pendingRecipe = new Recipe();
        }
        pendingRecipe.setIngredients(new ArrayList<>());
    }

    @When("I create the recipe")
    public void createRecipe() {
        lastResponse = given()
                .contentType(ContentType.JSON)
                .body(pendingRecipe)
                .when()
                .post(BASE_URL + API_PATH);

        // Extract ID if creation was successful
        if (lastResponse.getStatusCode() == 201) {
            Recipe created = lastResponse.as(Recipe.class);
            lastCreatedRecipeId = created.getId();
        }
    }

    @Then("the recipe should be successfully created with status {int}")
    public void recipeShouldBeCreated(int status) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(status);
    }

    @Then("the response should contain the recipe with id")
    public void responseShouldContainRecipeId() {
        Recipe created = lastResponse.as(Recipe.class);
        assertThat(created.getId()).isNotNull().isPositive();
    }

    // Duplicate title checks
    @Given("there is an existing recipe with title {string}")
    public void createExistingRecipe(String title) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription("Test recipe");
        recipe.setDifficulty(Difficulty.EASY);
        recipe.setPreparationTime(15);
        recipe.setServings(2);
        recipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Sample Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(recipe);
        recipe.getIngredients().add(ingredient);

        lastResponse = given()
                .contentType(ContentType.JSON)
                .body(recipe)
                .when()
                .post(BASE_URL + API_PATH);
    }

    @And("I have a recipe with title {string}")
    public void recipeWithTitle(String title) {
        pendingRecipe = new Recipe();
        pendingRecipe.setTitle(title);
        pendingRecipe.setDescription("Test recipe");
        pendingRecipe.setDifficulty(Difficulty.EASY);
        pendingRecipe.setPreparationTime(15);
        pendingRecipe.setServings(2);
        pendingRecipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Sample Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(pendingRecipe);
        pendingRecipe.getIngredients().add(ingredient);
    }

    @Then("the request should fail with status {int}")
    public void requestShouldFailWithStatus(int status) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(status);
    }

    @Then("the error message should indicate duplicate title")
    public void errorMessageIndicatesDuplicate() {
        String body = lastResponse.getBody().asString();
        assertThat(body).contains("already exists");
    }

    // Retrieve recipes
    @Given("there are {int} recipes in the database")
    public void createMultipleRecipes(int count) {
        for (int i = 1; i <= count; i++) {
            Recipe recipe = new Recipe();
            recipe.setTitle("Recipe " + i);
            recipe.setDescription("Description " + i);
            recipe.setDifficulty(Difficulty.EASY);
            recipe.setPreparationTime(10);
            recipe.setServings(2);
            recipe.setIngredients(new ArrayList<>());

            Ingredient ingredient = new Ingredient();
            ingredient.setName("Ingredient " + i);
            ingredient.setAmount(1.0);
            ingredient.setUnit(Unit.PIECE);
            ingredient.setRecipe(recipe);
            recipe.getIngredients().add(ingredient);

            given()
                    .contentType(ContentType.JSON)
                    .body(recipe)
                    .when()
                    .post(BASE_URL + API_PATH);
        }
    }

    @When("I retrieve all recipes")
    public void retrieveAllRecipes() {
        lastResponse = given()
                .contentType(ContentType.JSON)
                .when()
                .get(BASE_URL + API_PATH);
    }

    @Then("I should receive a list with {int} recipes")
    public void shouldReceiveListOfRecipes(int count) {
        Recipe[] recipes = lastResponse.as(Recipe[].class);
        assertThat(recipes).hasSize(count);
    }

    @Then("the response status should be {int}")
    public void responseStatusShouldBe(int status) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(status);
    }

    // Get specific recipe
    @Given("there is a recipe with id {long} and title {string}")
    public void createRecipeWithIdAndTitle(long id, String title) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription("Description");
        recipe.setDifficulty(Difficulty.EASY);
        recipe.setPreparationTime(10);
        recipe.setServings(2);
        recipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(recipe);
        recipe.getIngredients().add(ingredient);

        Response response = given()
                .contentType(ContentType.JSON)
                .body(recipe)
                .when()
                .post(BASE_URL + API_PATH);
        
        if (response.getStatusCode() == 201) {
            Recipe created = response.as(Recipe.class);
            recipeIdForScenario = created.getId();
        }
    }

    @Given("there is a recipe with id {long}")
    public void createRecipeWithId(long id) {
        Recipe recipe = new Recipe();
        recipe.setTitle("Recipe " + System.currentTimeMillis());
        recipe.setDescription("Test recipe");
        recipe.setDifficulty(Difficulty.EASY);
        recipe.setPreparationTime(10);
        recipe.setServings(2);
        recipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(recipe);
        recipe.getIngredients().add(ingredient);

        Response response = given()
                .contentType(ContentType.JSON)
                .body(recipe)
                .when()
                .post(BASE_URL + API_PATH);
        
        if (response.getStatusCode() == 201) {
            Recipe created = response.as(Recipe.class);
            recipeIdForScenario = created.getId();
        }
    }

    @When("I retrieve the recipe with id {long}")
    public void retrieveRecipeById(long id) {
        // Use stored recipe ID if available (for scenarios that create recipes first)
        long actualId = (recipeIdForScenario > 0 && id == 1) ? recipeIdForScenario : id;
        lastResponse = given()
                .contentType(ContentType.JSON)
                .when()
                .get(BASE_URL + API_PATH + "/" + actualId);
    }

    @Then("the response should contain a recipe with title {string}")
    public void responseShouldContainRecipeWithTitle(String title) {
        Recipe recipe = lastResponse.as(Recipe.class);
        assertThat(recipe.getTitle()).isEqualTo(title);
    }

    @Then("the error message should indicate recipe not found")
    public void errorMessageRecipeNotFound() {
        String body = lastResponse.getBody().asString();
        // Check status code first, then verify error message if body is not empty
        assertThat(lastResponse.getStatusCode()).isEqualTo(404);
        if (!body.isEmpty()) {
            assertThat(body.toLowerCase()).contains("not found");
        }
    }

    // Update recipe
    @Given("I have updated recipe with the following details:")
    public void createUpdateRecipeWithDetails(DataTable dataTable) {
        updateRecipe = new Recipe();
        Map<String, String> data = dataTable.asMap(String.class, String.class);

        if (data.containsKey("title")) {
            updateRecipe.setTitle(data.get("title"));
        }
        if (data.containsKey("description")) {
            updateRecipe.setDescription(data.get("description"));
        }
        if (data.containsKey("difficulty")) {
            updateRecipe.setDifficulty(Difficulty.valueOf(data.get("difficulty")));
        }
        if (data.containsKey("preparationTime")) {
            updateRecipe.setPreparationTime(Integer.parseInt(data.get("preparationTime")));
        }
        if (data.containsKey("servings")) {
            updateRecipe.setServings(Integer.parseInt(data.get("servings")));
        }

        updateRecipe.setIngredients(new ArrayList<>());
        Ingredient ingredient = new Ingredient();
        ingredient.setName("Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(updateRecipe);
        updateRecipe.getIngredients().add(ingredient);
    }

    @And("I have updated recipe with title {string} with id {long}")
    public void updateRecipeWithTitle(String title, long id) {
        updateRecipe = new Recipe();
        updateRecipe.setTitle(title);
        updateRecipe.setDescription("Updated description");
        updateRecipe.setDifficulty(Difficulty.MEDIUM);
        updateRecipe.setPreparationTime(20);
        updateRecipe.setServings(4);
        updateRecipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(updateRecipe);
        updateRecipe.getIngredients().add(ingredient);
    }

    @And("I have updated recipe with title {string}")
    public void updateRecipeWithTitleOnly(String title) {
        updateRecipe = new Recipe();
        updateRecipe.setTitle(title);
        updateRecipe.setDescription("Updated description");
        updateRecipe.setDifficulty(Difficulty.MEDIUM);
        updateRecipe.setPreparationTime(20);
        updateRecipe.setServings(4);
        updateRecipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(updateRecipe);
        updateRecipe.getIngredients().add(ingredient);
    }

    @When("I update the recipe with id {long}")
    public void updateRecipe(long id) {
        // Use stored recipe ID if available (for scenarios that create recipes first)
        long actualId = (recipeIdForScenario > 0 && id == 1) ? recipeIdForScenario : id;
        if (secondRecipeId > 0 && id == 2) {
            actualId = secondRecipeId;
        }
        lastResponse = given()
                .contentType(ContentType.JSON)
                .body(updateRecipe)
                .when()
                .put(BASE_URL + API_PATH + "/" + actualId);
    }

    @Then("the recipe should be successfully updated with status {int}")
    public void recipeShouldBeUpdated(int status) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(status);
    }

    @Then("the response should contain the updated title {string}")
    public void responseShouldContainUpdatedTitle(String title) {
        Recipe updated = lastResponse.as(Recipe.class);
        assertThat(updated.getTitle()).isEqualTo(title);
    }

    @And("there is an existing recipe with title {string} with id {long}")
    public void createRecipeWithTitleAndId(String title, long id) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription("Description");
        recipe.setDifficulty(Difficulty.EASY);
        recipe.setPreparationTime(10);
        recipe.setServings(2);
        recipe.setIngredients(new ArrayList<>());

        Ingredient ingredient = new Ingredient();
        ingredient.setName("Ingredient");
        ingredient.setAmount(1.0);
        ingredient.setUnit(Unit.PIECE);
        ingredient.setRecipe(recipe);
        recipe.getIngredients().add(ingredient);

        Response response = given()
                .contentType(ContentType.JSON)
                .body(recipe)
                .when()
                .post(BASE_URL + API_PATH);
        
        if (response.getStatusCode() == 201) {
            Recipe created = response.as(Recipe.class);
            // Track the second recipe for duplicate title test
            if (id == 2) {
                secondRecipeId = created.getId();
            }
        }
    }

    // Delete recipe
    @When("I delete the recipe with id {long}")
    public void deleteRecipe(long id) {
        // Use stored recipe ID if available (for scenarios that create recipes first)
        long actualId = (recipeIdForScenario > 0 && id == 1) ? recipeIdForScenario : id;
        lastResponse = given()
                .contentType(ContentType.JSON)
                .when()
                .delete(BASE_URL + API_PATH + "/" + actualId);
    }

    @Then("the recipe should be successfully deleted with status {int}")
    public void recipeShouldBeDeleted(int status) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(status);
    }

    @Then("the recipe with id {long} should no longer exist")
    public void recipeShouldNotExist(long id) {
        // Use stored recipe ID if available (for scenarios that create recipes first)
        long actualId = (recipeIdForScenario > 0 && id == 1) ? recipeIdForScenario : id;
        Response response = given()
                .contentType(ContentType.JSON)
                .when()
                .get(BASE_URL + API_PATH + "/" + actualId);

        assertThat(response.getStatusCode()).isEqualTo(404);
    }
}
