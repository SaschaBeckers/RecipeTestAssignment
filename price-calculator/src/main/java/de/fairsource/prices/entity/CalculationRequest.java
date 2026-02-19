package de.fairsource.prices.entity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CalculationRequest {

    @NotEmpty
    @Valid
    private List<IngredientRequest> ingredients;

    public List<IngredientRequest> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<IngredientRequest> ingredients) {
        this.ingredients = ingredients;
    }
}
