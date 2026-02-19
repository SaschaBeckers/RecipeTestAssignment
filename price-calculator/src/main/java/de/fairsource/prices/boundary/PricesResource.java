package de.fairsource.prices.boundary;

import de.fairsource.prices.entity.CalculationRequest;
import de.fairsource.prices.entity.CalculationResponse;
import de.fairsource.prices.entity.IngredientPrice;
import de.fairsource.prices.entity.IngredientRequest;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Path("/api/prices")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PricesResource {

    @Inject
    PriceRepository priceRepository;

    @POST
    @Path("/calculations")
    public CalculationResponse calculate(@Valid CalculationRequest request) {
        List<IngredientPrice> ingredientPrices = request.getIngredients().stream()
                .map(this::calculateIngredientPrice)
                .toList();

        double totalPrice = ingredientPrices.stream()
                .mapToDouble(IngredientPrice::getTotalPrice)
                .sum();

        return new CalculationResponse(ingredientPrices, round(totalPrice));
    }

    private IngredientPrice calculateIngredientPrice(IngredientRequest ingredient) {
        double unitPrice = priceRepository.getUnitPrice(ingredient.getName());
        double totalPrice = unitPrice * ingredient.getAmount();
        return new IngredientPrice(
                ingredient.getName(),
                ingredient.getAmount(),
                ingredient.getUnit(),
                unitPrice,
                round(totalPrice)
        );
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
