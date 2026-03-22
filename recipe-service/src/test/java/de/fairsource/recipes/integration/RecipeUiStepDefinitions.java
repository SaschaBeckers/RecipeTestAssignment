package de.fairsource.recipes.integration;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RecipeUiStepDefinitions {

    private WebDriver driver;
    private WebDriverWait wait;
    private String currentRecipeTitle;
    private int recipeCountBefore;
    private static final String BASE_URL = "http://localhost:8080";

    private RecipeUITestHelper uiHelper;

    @Before
    public void setUp(Scenario scenario) {
        // Only initialize WebDriver for UI tests (@ui tag)
        if (!scenario.getSourceTagNames().contains("@ui")) {
            return;
        }
        
        uiHelper = new RecipeUITestHelper();
        uiHelper.setUp();
        this.driver = uiHelper.getDriver();
        this.wait = uiHelper.getWait();
    }

    @After
    public void tearDown() {
        if (uiHelper != null) {
            uiHelper.tearDown();
        }
    }

    // Background/Given steps
    @Given("user is on the recipe application homepage")
    public void userIsOnHomepage() {
        driver.get(BASE_URL + "/index.html");
        uiHelper.waitForPageLoad();
    }

    @Given("there is at least one recipe available")
    public void ensureAtLeastOneRecipeExists() {
        if (uiHelper.hasNoRecipes()) {
            uiHelper.createSampleRecipe("Sample Recipe - " + System.currentTimeMillis());
        }
        // Capture recipe count for later deletion verification (while still on list page)
        recipeCountBefore = uiHelper.getRecipeCount();
    }

    // When steps - Recipe Creation
    @When("user creates a recipe with the following details:")
    public void userCreatesRecipe(DataTable dataTable) {
        Map<String, String> details = dataTable.asMap(String.class, String.class);

        // Generate unique title by appending timestamp
        if (details.containsKey("title")) {
            currentRecipeTitle = details.get("title") + " - " + System.currentTimeMillis();
        } else {
            currentRecipeTitle = "Recipe - " + System.currentTimeMillis();
        }

        uiHelper.clickPrimaryButton();
        uiHelper.fillRecipeFormPublic(
                currentRecipeTitle,
                details.getOrDefault("description", ""),
                details.getOrDefault("difficulty", "EASY"),
                details.getOrDefault("prep_time", "10"),
                details.getOrDefault("servings", "2")
        );
    }

    @And("user adds the following ingredients:")
    public void userAddsIngredients(DataTable dataTable) {
        List<Map<String, String>> ingredients = dataTable.asMaps(String.class, String.class);

        for (int i = 0; i < ingredients.size(); i++) {
            Map<String, String> ingredient = ingredients.get(i);
            uiHelper.addIngredient(
                    ingredient.get("name"),
                    ingredient.get("amount"),
                    ingredient.get("unit")
            );

            // Click add button except for the last ingredient
            if (i < ingredients.size() - 1) {
                uiHelper.clickAddIngredientButton();
            }
        }

        // Click primary button to submit the form
        uiHelper.clickPrimaryButton();
    }

    // When steps - Recipe Viewing
    @When("user views the first recipe")
    public void userViewsFirstRecipe() {
        uiHelper.clickFirstRecipe();
    }

    // When steps - Recipe Deletion
    @When("user clicks the delete button")
    public void userClicksDeleteButton() {
        uiHelper.clickDeleteButton();
    }

    @And("user confirms the deletion")
    public void userConfirmsDeletion() {
        uiHelper.confirmDeletionDialog();
    }

    // Then steps - Recipe Creation
    @Then("recipe is created and price section is displayed")
    public void recipeIsCreatedAndPriceDisplayed() {
        assertThat(uiHelper.isPriceSectionDisplayed()).isTrue();
    }

    @And("recipe appears in the recipes list")
    public void recipeAppearsInList() {
        uiHelper.navigateBackToList();
        assertThat(uiHelper.isRecipeTitleInList(currentRecipeTitle)).isTrue();
    }

    // Then steps - Recipe Details
    @Then("recipe title is displayed")
    public void recipeTitleIsDisplayed() {
        assertThat(uiHelper.getRecipeTitle_Public().isDisplayed()).isTrue();
    }

    @And("recipe ingredients are shown")
    public void ingredientsAreShown() {
        String ingredientText = uiHelper.getIngredientsText();
        assertThat(ingredientText).isNotEmpty();
    }

    @And("total price information is displayed")
    public void priceInformationIsDisplayed() {
        String priceText = uiHelper.getPriceText();
        assertThat(priceText).contains("Total Price");
    }

    // Then steps - Recipe Deletion
    @Then("user is returned to the recipe list")
    public void userIsReturnedToList() {
        uiHelper.waitForRecipeList();
    }

    @And("recipe count has decreased")
    public void recipeCountHasDecreased() {
        // If we deleted the last recipe, the "No recipes found" message should be displayed
        if (recipeCountBefore == 1) {
            assertThat(uiHelper.hasNoRecipes()).isTrue();
        } else {
            // Otherwise, verify the count decreased
            int recipeCountAfter = uiHelper.getRecipeCount();
            assertThat(recipeCountAfter).isLessThan(recipeCountBefore);
        }
    }
}
