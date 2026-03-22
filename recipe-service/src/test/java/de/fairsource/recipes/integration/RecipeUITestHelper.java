package de.fairsource.recipes.integration;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Helper class for UI tests that encapsulates all Selenium interactions.
 * This allows step definitions to focus on BDD semantics rather than implementation details.
 */
public class RecipeUITestHelper {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "http://localhost:8080";
    private static final int TIMEOUT_SECONDS = 10;

     // Page locators
    private static final By BTN_PRIMARY = By.className("btn-primary");
    private static final By RECIPE_ITEMS = By.xpath("//tbody/tr");
    private static final By NO_RECIPES_MESSAGE = By.xpath("//p[contains(text(), 'No recipes found')]");

    // Form locators
    private static final By INPUT_TITLE = By.id("title");
    private static final By INPUT_DESCRIPTION = By.id("description");
    private static final By SELECT_DIFFICULTY = By.id("difficulty");
    private static final By INPUT_PREP_TIME = By.id("preparationTime");
    private static final By INPUT_SERVINGS = By.id("servings");
    private static final By BTN_ADD_INGREDIENT = By.id("addIngredient");
    private static final By INPUT_INGREDIENT_NAME = By.name("ingredientName");
    private static final By INPUT_INGREDIENT_AMOUNT = By.name("ingredientAmount");
    private static final By SELECT_INGREDIENT_UNIT = By.name("ingredientUnit");

    // Recipe details locators
    private static final By RECIPE_TITLE = By.tagName("h1");
    private static final By INGREDIENTS_LIST = By.className("ingredient-list");
    private static final By TOTAL_PRICE = By.className("price-section");
    private static final By BACK_LINK = By.cssSelector("p.back-link a");
    private static final By PRICE_SECTION = By.className("price-section");

    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));
    }

    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }

    public WebDriverWait getWait() {
        return wait;
    }

    // Page navigation
    public void waitForPageLoad() {
        wait.until(ExpectedConditions.presenceOfElementLocated(BTN_PRIMARY));
    }

    public void waitForRecipeList() {
        // Wait for either recipe items to be present OR the "no recipes" message
        wait.until(driver -> {
            try {
                driver.findElement(RECIPE_ITEMS);
                return true; // Recipe items are present
            } catch (Exception e) {
                try {
                    driver.findElement(NO_RECIPES_MESSAGE);
                    return true; // "No recipes found" message is present
                } catch (Exception e2) {
                    return false; // Neither is present yet
                }
            }
        });
    }

    // Recipe list checks
    public boolean hasNoRecipes() {
        try {
            driver.findElement(NO_RECIPES_MESSAGE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public int getRecipeCount() {
        return driver.findElements(RECIPE_ITEMS).size();
    }

    public boolean isRecipeTitleInList(String title) {
        List<WebElement> links = driver.findElements(By.xpath("//a[contains(text(), '" + title + "')]"));
        return !links.isEmpty();
    }

    // Button clicks
    public void clickPrimaryButton() {
        getPrimaryButton().click();
    }

    public void clickAddIngredientButton() {
        getAddIngredientButton().click();
    }

    public void clickFirstRecipe() {
        List<WebElement> recipeItems = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(RECIPE_ITEMS)
        );
        var firstRow = recipeItems.get(0);
        var firstRecipeLink = wait.until(
                ExpectedConditions.elementToBeClickable(firstRow.findElement(By.tagName("a")))
        );
        firstRecipeLink.click();
    }

    public void clickDeleteButton() {
        var deleteButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("button.btn-delete"))
        );
        deleteButton.click();
    }

    // Ingredient addition
    public void addIngredient(String name, String amount, String unit) {
        try {
            var ingredientNameInput = getIngredientNameInput();
            ingredientNameInput.sendKeys(name);

            var ingredientAmountInput = getIngredientAmountInput();
            ingredientAmountInput.clear();
            ingredientAmountInput.sendKeys(amount);

            var unitSelect = getIngredientUnitSelect();
            unitSelect.selectByValue(unit);
        } catch (Exception e) {
            // Ingredient form might have different structure
        }
    }

    public void navigateBackToList() {
        getBackLink().click();
        waitForRecipeList();
    }

    // Confirmations
    public void confirmDeletionDialog() {
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
    }

    // Form filling
    private void fillRecipeForm(String title, String description, String difficulty, String prepTime, String servings) {
        WebElement titleInput = getTitleInput();
        titleInput.clear();
        titleInput.sendKeys(title);

        getDescriptionInput().sendKeys(description);
        getDifficultySelect().selectByValue(difficulty);

        WebElement prepTimeInput = getPrepTimeInput();
        prepTimeInput.clear();
        prepTimeInput.sendKeys(prepTime);

        WebElement servingsInput = getServingsInput();
        servingsInput.clear();
        servingsInput.sendKeys(servings);
    }

    public void fillRecipeFormPublic(String title, String description, String difficulty, String prepTime, String servings) {
        fillRecipeForm(title, description, difficulty, prepTime, servings);
    }

    // Getters
    private WebElement getPrimaryButton() {
        return wait.until(ExpectedConditions.elementToBeClickable(BTN_PRIMARY));
    }

    private WebElement getTitleInput() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(INPUT_TITLE));
    }

    private WebElement getDescriptionInput() {
        return driver.findElement(INPUT_DESCRIPTION);
    }

    private Select getDifficultySelect() {
        return new Select(driver.findElement(SELECT_DIFFICULTY));
    }

    private WebElement getPrepTimeInput() {
        return driver.findElement(INPUT_PREP_TIME);
    }

    private WebElement getServingsInput() {
        return driver.findElement(INPUT_SERVINGS);
    }

    private WebElement getAddIngredientButton() {
        return driver.findElement(BTN_ADD_INGREDIENT);
    }

    private WebElement getIngredientNameInput() {
        var elements = driver.findElements(INPUT_INGREDIENT_NAME);
        return elements.get(elements.size() - 1);
    }

    private WebElement getIngredientAmountInput() {
        var elements = driver.findElements(INPUT_INGREDIENT_AMOUNT);
        return elements.get(elements.size() - 1);
    }

    private Select getIngredientUnitSelect() {
        var elements = driver.findElements(SELECT_INGREDIENT_UNIT);
        return new Select(elements.get(elements.size() - 1));
    }

    private WebElement getRecipeTitle() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(RECIPE_TITLE));
    }

    private WebElement getIngredientsList() {
        return driver.findElement(INGREDIENTS_LIST);
    }

    private WebElement getPriceElement() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(PRICE_SECTION));
    }

    private WebElement getBackLink() {
        return driver.findElement(BACK_LINK);
    }

    // Element retrieval
    public WebElement getRecipeTitle_Public() {
        return getRecipeTitle();
    }

    public String getIngredientsText() {
        return getIngredientsList().getText();
    }

    public String getPriceText() {
        return getPriceElement().getText();
    }

    public boolean isPriceSectionDisplayed() {
        try {
            return getPriceElement().isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Sample recipe creation
    public void createSampleRecipe(String title) {
        clickPrimaryButton();

        WebElement titleInput = getTitleInput();
        titleInput.sendKeys(title);

        getDifficultySelect().selectByValue("EASY");
        getPrepTimeInput().sendKeys("10");
        getServingsInput().sendKeys("2");

        addIngredient("Sample Ingredient", "1", "PIECE");

        clickPrimaryButton();

        // Wait for creation to complete
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Go back to the list
        getBackLink().click();
    }
}
