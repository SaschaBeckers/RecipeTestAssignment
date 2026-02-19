package de.fairsource.prices.entity;

public class IngredientPrice {

    private String name;
    private double amount;
    private String unit;
    private double unitPrice;
    private double totalPrice;

    public IngredientPrice() {
    }

    public IngredientPrice(String name, double amount, String unit, double unitPrice, double totalPrice) {
        this.name = name;
        this.amount = amount;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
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
