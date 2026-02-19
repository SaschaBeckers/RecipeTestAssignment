package de.fairsource.recipes.control;

import java.util.List;

public class PriceCalculationResponse {

    private List<IngredientPriceItem> ingredientPrices;
    private double totalPrice;

    public List<IngredientPriceItem> getIngredientPrices() {
        return ingredientPrices;
    }

    public void setIngredientPrices(List<IngredientPriceItem> ingredientPrices) {
        this.ingredientPrices = ingredientPrices;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public static class IngredientPriceItem {
        private String name;
        private double amount;
        private String unit;
        private double unitPrice;
        private double totalPrice;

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

        public double getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(double unitPrice) {
            this.unitPrice = unitPrice;
        }

        public double getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(double totalPrice) {
            this.totalPrice = totalPrice;
        }
    }
}
