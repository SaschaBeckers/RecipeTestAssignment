package de.fairsource.prices.unit;

import de.fairsource.prices.boundary.PriceRepository;
import de.fairsource.prices.boundary.PricesResource;
import de.fairsource.prices.entity.CalculationRequest;
import de.fairsource.prices.entity.CalculationResponse;
import de.fairsource.prices.entity.IngredientPrice;
import de.fairsource.prices.entity.IngredientRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for PricesResource - tests the price calculation logic
 * with a test implementation of PriceRepository.
 */
@DisplayName("Price Calculator Unit Tests - Testing PricesResource")
public class PriceCalculationTest {

    private PricesResource pricesResource;

    @BeforeEach
    void setUp() throws Exception {
        pricesResource = new PricesResource();
        Field field = PricesResource.class.getDeclaredField("priceRepository");
        field.setAccessible(true);
        field.set(pricesResource, new PriceRepository());
    }

    private IngredientRequest createIngredient(String name, double amount, String unit) {
        IngredientRequest ingredient = new IngredientRequest();
        ingredient.setName(name);
        ingredient.setAmount(amount);
        ingredient.setUnit(unit);
        return ingredient;
    }

    private CalculationRequest createRequest(List<IngredientRequest> ingredients) {
        CalculationRequest request = new CalculationRequest();
        request.setIngredients(ingredients);
        return request;
    }

    @Test
    @DisplayName("Given: ingredients with unit prices, When: calculating total price, Then: result is correct")
    void testCalculateTotalPrice() {
        // Given: 2 eggs at 0.30 each + 10 grams butter at 0.012 each
        // Expected: (2 * 0.30) + (10 * 0.012) = 0.60 + 0.12 = 0.72
        List<IngredientRequest> ingredients = new ArrayList<>();
        ingredients.add(createIngredient("eggs", 2.0, "PIECE"));
        ingredients.add(createIngredient("butter", 10.0, "GRAM"));
        CalculationRequest request = createRequest(ingredients);

        // When
        CalculationResponse response = pricesResource.calculate(request);

        // Then
        assertThat(response.getTotalPrice()).isEqualTo(0.72);
        assertThat(response.getIngredientPrices()).hasSize(2);
    }

    @Test
    @DisplayName("Given: single ingredient, When: calculating, Then: ingredient price breakdown is correct")
    void testIngredientPriceBreakdown() {
        // Given: 3 eggs at 0.30 each = 0.90
        List<IngredientRequest> ingredients = new ArrayList<>();
        ingredients.add(createIngredient("eggs", 3.0, "PIECE"));
        CalculationRequest request = createRequest(ingredients);

        // When
        CalculationResponse response = pricesResource.calculate(request);

        // Then
        assertThat(response.getIngredientPrices()).hasSize(1);
        IngredientPrice eggPrice = response.getIngredientPrices().get(0);
        assertThat(eggPrice.getName()).isEqualTo("eggs");
        assertThat(eggPrice.getAmount()).isEqualTo(3.0);
        assertThat(eggPrice.getUnitPrice()).isEqualTo(0.30);
        assertThat(eggPrice.getTotalPrice()).isEqualTo(0.90);
    }

    @Test
    @DisplayName("Given: large numbers, When: calculating, Then: precision is maintained")
    void testLargePriceCalculation() {
        // Given: 1000 pieces of garlic at 0.10 each = 100.00
        List<IngredientRequest> ingredients = new ArrayList<>();
        ingredients.add(createIngredient("garlic", 1000.0, "UNIT"));
        CalculationRequest request = createRequest(ingredients);

        // When
        CalculationResponse response = pricesResource.calculate(request);

        // Then
        assertThat(response.getTotalPrice()).isEqualTo(100.00);
    }

    @Test
    @DisplayName("Given: minimum priced item, When: calculating, Then: precision maintained")
    void testMinimumPriceItem() {
        // Given: 10 grams of salt at 0.001 each = 0.01
        List<IngredientRequest> ingredients = new ArrayList<>();
        ingredients.add(createIngredient("salt", 10.0, "GRAM"));
        CalculationRequest request = createRequest(ingredients);

        // When
        CalculationResponse response = pricesResource.calculate(request);

        // Then
        assertThat(response.getTotalPrice()).isEqualTo(0.01);
    }

    @Test
    @DisplayName("Given: multiple ingredients with various prices, When: calculating, Then: all prices sum correctly")
    void testMultipleIngredientsSum() {
        // Given: multiple ingredients
        // eggs: 2 * 0.30 = 0.60
        // butter: 5 * 0.012 = 0.06
        // salt: 2 * 0.001 = 0.002 (rounds to 0.00)
        // Total expected: 0.66
        List<IngredientRequest> ingredients = new ArrayList<>();
        ingredients.add(createIngredient("eggs", 2.0, "UNIT"));
        ingredients.add(createIngredient("butter", 5.0, "UNIT"));
        ingredients.add(createIngredient("salt", 2.0, "UNIT"));
        CalculationRequest request = createRequest(ingredients);

        // When
        CalculationResponse response = pricesResource.calculate(request);

        // Then
        assertThat(response.getTotalPrice()).isEqualTo(0.66);
    }

}
