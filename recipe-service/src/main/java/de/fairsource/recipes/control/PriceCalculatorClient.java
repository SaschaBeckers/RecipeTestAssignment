package de.fairsource.recipes.control;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/api/prices")
@RegisterRestClient(configKey = "price-calculator")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface PriceCalculatorClient {

    @POST
    @Path("/calculations")
    PriceCalculationResponse calculate(PriceCalculationRequest request);
}
