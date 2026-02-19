package de.fairsource.recipes.control;

import java.util.List;

public class PriceCalculationRequest {

    private List<IngredientItem> ingredients;

    public PriceCalculationRequest() {
    }

    public PriceCalculationRequest(List<IngredientItem> ingredients) {
        this.ingredients = ingredients;
    }

    public List<IngredientItem> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<IngredientItem> ingredients) {
        this.ingredients = ingredients;
    }

    public static class IngredientItem {
        private String name;
        private double amount;
        private String unit;

        public IngredientItem() {
        }

        public IngredientItem(String name, double amount, String unit) {
            this.name = name;
            this.amount = amount;
            this.unit = unit;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }
    }
}
