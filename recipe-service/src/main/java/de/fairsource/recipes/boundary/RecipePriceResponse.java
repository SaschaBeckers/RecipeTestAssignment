package de.fairsource.recipes.boundary;

import de.fairsource.recipes.control.PriceCalculationResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class RecipePriceResponse {

    private Long recipeId;
    private String recipeTitle;
    private int servings;
    private double totalPrice;
    private double pricePerServing;
    private List<PriceCalculationResponse.IngredientPriceItem> ingredientPrices;

    public RecipePriceResponse() {
    }

    public RecipePriceResponse(Long recipeId, String recipeTitle, int servings,
                               double totalPrice, List<PriceCalculationResponse.IngredientPriceItem> ingredientPrices) {
        this.recipeId = recipeId;
        this.recipeTitle = recipeTitle;
        this.servings = servings;
        this.totalPrice = totalPrice;
        this.pricePerServing = BigDecimal.valueOf(totalPrice)
                .divide(BigDecimal.valueOf(servings), 2, RoundingMode.HALF_UP)
                .doubleValue();
        this.ingredientPrices = ingredientPrices;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(Long recipeId) {
        this.recipeId = recipeId;
    }

    public String getRecipeTitle() {
        return recipeTitle;
    }

    public void setRecipeTitle(String recipeTitle) {
        this.recipeTitle = recipeTitle;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getPricePerServing() {
        return pricePerServing;
    }

    public void setPricePerServing(double pricePerServing) {
        this.pricePerServing = pricePerServing;
    }

    public List<PriceCalculationResponse.IngredientPriceItem> getIngredientPrices() {
        return ingredientPrices;
    }

    public void setIngredientPrices(List<PriceCalculationResponse.IngredientPriceItem> ingredientPrices) {
        this.ingredientPrices = ingredientPrices;
    }
}
