package de.fairsource.prices.entity;

import java.util.List;

public class CalculationResponse {

    private List<IngredientPrice> ingredientPrices;
    private double totalPrice;

    public CalculationResponse() {
    }

    public CalculationResponse(List<IngredientPrice> ingredientPrices, double totalPrice) {
        this.ingredientPrices = ingredientPrices;
        this.totalPrice = totalPrice;
    }

    public List<IngredientPrice> getIngredientPrices() {
        return ingredientPrices;
    }

    public void setIngredientPrices(List<IngredientPrice> ingredientPrices) {
        this.ingredientPrices = ingredientPrices;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
}
