package de.fairsource.recipes.boundary;

import de.fairsource.recipes.control.PriceCalculationRequest;
import de.fairsource.recipes.control.PriceCalculationResponse;
import de.fairsource.recipes.control.PriceCalculatorClient;
import de.fairsource.recipes.control.RecipeRepository;
import de.fairsource.recipes.entity.Ingredient;
import de.fairsource.recipes.entity.Recipe;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.net.URI;
import java.util.List;

@Path("/api/recipes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RecipesResource {

    @Inject
    RecipeRepository recipeRepository;

    @RestClient
    PriceCalculatorClient priceCalculatorClient;

    @GET
    public List<Recipe> listAll() {
        return recipeRepository.listAll();
    }

    @GET
    @Path("/{id}")
    public Recipe getById(@PathParam("id") Long id) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }
        return recipe;
    }

    @POST
    @Transactional
    public Response create(@Valid Recipe recipe, @Context UriInfo uriInfo) {
        if (recipeRepository.existsByTitle(recipe.getTitle())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"A recipe with this title already exists\"}")
                    .build();
        }

        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredient.setRecipe(recipe);
        }

        recipeRepository.persist(recipe);

        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(recipe.getId())).build();
        return Response.created(location).entity(recipe).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid Recipe updated) {
        Recipe existing = recipeRepository.findById(id);
        if (existing == null) {
            throw new NotFoundException("Recipe not found");
        }

        if (recipeRepository.existsByTitleAndIdNot(updated.getTitle(), id)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"A recipe with this title already exists\"}")
                    .build();
        }

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setDifficulty(updated.getDifficulty());
        existing.setPreparationTime(updated.getPreparationTime());
        existing.setServings(updated.getServings());

        existing.getIngredients().clear();
        for (Ingredient ingredient : updated.getIngredients()) {
            ingredient.setRecipe(existing);
            existing.getIngredients().add(ingredient);
        }

        return Response.ok(existing).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }
        recipeRepository.delete(recipe);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/price")
    public Response calculatePrice(@PathParam("id") Long id) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }

        try {
            List<PriceCalculationRequest.IngredientItem> items = recipe.getIngredients().stream()
                    .map(i -> new PriceCalculationRequest.IngredientItem(
                            i.getName(), i.getAmount(), i.getUnit().name()))
                    .toList();

            PriceCalculationResponse priceResponse = priceCalculatorClient.calculate(
                    new PriceCalculationRequest(items));

            RecipePriceResponse response = new RecipePriceResponse(
                    recipe.getId(),
                    recipe.getTitle(),
                    recipe.getServings(),
                    priceResponse.getTotalPrice(),
                    priceResponse.getIngredientPrices()
            );

            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity("{\"error\": \"Price calculator service is not available\"}")
                    .build();
        }
    }
}
