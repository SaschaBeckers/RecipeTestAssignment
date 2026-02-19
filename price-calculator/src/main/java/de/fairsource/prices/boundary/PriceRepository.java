package de.fairsource.prices.boundary;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

@ApplicationScoped
public class PriceRepository {

    private static final double DEFAULT_UNIT_PRICE = 0.01;

    private final Map<String, Double> unitPrices = Map.ofEntries(
            Map.entry("spaghetti", 0.005),
            Map.entry("eggs", 0.30),
            Map.entry("parmesan", 0.02),
            Map.entry("guanciale", 0.03),
            Map.entry("olive oil", 0.01),
            Map.entry("tomatoes", 0.004),
            Map.entry("garlic", 0.10),
            Map.entry("basil", 0.15),
            Map.entry("flour", 0.002),
            Map.entry("sugar", 0.003),
            Map.entry("butter", 0.012),
            Map.entry("milk", 0.002),
            Map.entry("salt", 0.001),
            Map.entry("pepper", 0.05),
            Map.entry("onion", 0.15),
            Map.entry("cream", 0.005)
    );

    public double getUnitPrice(String ingredientName) {
        return unitPrices.getOrDefault(ingredientName.toLowerCase(), DEFAULT_UNIT_PRICE);
    }
}
