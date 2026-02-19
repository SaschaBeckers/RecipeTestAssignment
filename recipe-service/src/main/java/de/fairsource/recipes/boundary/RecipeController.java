package de.fairsource.recipes.boundary;

import de.fairsource.recipes.control.PriceCalculationRequest;
import de.fairsource.recipes.control.PriceCalculationResponse;
import de.fairsource.recipes.control.PriceCalculatorClient;
import de.fairsource.recipes.control.RecipeRepository;
import de.fairsource.recipes.entity.Difficulty;
import de.fairsource.recipes.entity.Ingredient;
import de.fairsource.recipes.entity.Recipe;
import de.fairsource.recipes.entity.Unit;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.net.URI;
import java.util.List;

@Path("/")
public class RecipeController {

    @Inject
    Template index;

    @Inject
    Template detail;

    @Inject
    Template create;

    @Inject
    Template edit;

    @Inject
    RecipeRepository recipeRepository;

    @RestClient
    PriceCalculatorClient priceCalculatorClient;

    @GET
    @Path("/")
    public Response redirectToIndex() {
        return Response.seeOther(URI.create("/index.html")).build();
    }

    @GET
    @Path("/index.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance listAll() {
        return index.data("recipes", recipeRepository.listAll());
    }

    @GET
    @Path("/recipes/{id}.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getDetail(@PathParam("id") Long id) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }

        Double totalPrice = null;
        Double pricePerServing = null;
        List<PriceCalculationResponse.IngredientPriceItem> ingredientPrices = null;

        try {
            List<PriceCalculationRequest.IngredientItem> items = recipe.getIngredients().stream()
                    .map(i -> new PriceCalculationRequest.IngredientItem(
                            i.getName(), i.getAmount(), i.getUnit().name()))
                    .toList();
            PriceCalculationResponse priceResponse = priceCalculatorClient.calculate(
                    new PriceCalculationRequest(items));
            totalPrice = priceResponse.getTotalPrice();
            pricePerServing = Math.round(totalPrice * 100.0 / recipe.getServings()) / 100.0;
            ingredientPrices = priceResponse.getIngredientPrices();
        } catch (Exception e) {
            // Price calculator not available, render without prices
        }

        return detail
                .data("recipe", recipe)
                .data("totalPrice", totalPrice)
                .data("pricePerServing", pricePerServing)
                .data("ingredientPrices", ingredientPrices);
    }

    @GET
    @Path("/recipes/create.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance showCreateForm() {
        return create
                .data("difficulties", Difficulty.values())
                .data("units", Unit.values());
    }

    @POST
    @Path("/recipes/create.html")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response handleCreate(
            @FormParam("title") String title,
            @FormParam("description") String description,
            @FormParam("difficulty") String difficulty,
            @FormParam("preparationTime") Integer preparationTime,
            @FormParam("servings") Integer servings,
            @FormParam("ingredientName") List<String> ingredientNames,
            @FormParam("ingredientAmount") List<String> ingredientAmounts,
            @FormParam("ingredientUnit") List<String> ingredientUnits) {

        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription(description);
        recipe.setDifficulty(Difficulty.valueOf(difficulty));
        recipe.setPreparationTime(preparationTime);
        recipe.setServings(servings);

        for (int i = 0; i < ingredientNames.size(); i++) {
            if (ingredientNames.get(i) != null && !ingredientNames.get(i).isBlank()) {
                Ingredient ingredient = new Ingredient();
                ingredient.setName(ingredientNames.get(i));
                ingredient.setAmount(Double.parseDouble(ingredientAmounts.get(i)));
                ingredient.setUnit(Unit.valueOf(ingredientUnits.get(i)));
                recipe.addIngredient(ingredient);
            }
        }

        recipeRepository.persist(recipe);
        return Response.seeOther(URI.create("/recipes/" + recipe.getId() + ".html")).build();
    }

    @GET
    @Path("/recipes/{id}/edit.html")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance showEditForm(@PathParam("id") Long id) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }
        return edit
                .data("recipe", recipe)
                .data("difficulties", Difficulty.values())
                .data("units", Unit.values());
    }

    @POST
    @Path("/recipes/{id}/edit.html")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response handleEdit(
            @PathParam("id") Long id,
            @FormParam("title") String title,
            @FormParam("description") String description,
            @FormParam("difficulty") String difficulty,
            @FormParam("preparationTime") Integer preparationTime,
            @FormParam("servings") Integer servings,
            @FormParam("ingredientName") List<String> ingredientNames,
            @FormParam("ingredientAmount") List<String> ingredientAmounts,
            @FormParam("ingredientUnit") List<String> ingredientUnits) {

        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }

        recipe.setTitle(title);
        recipe.setDescription(description);
        recipe.setDifficulty(Difficulty.valueOf(difficulty));
        recipe.setPreparationTime(preparationTime);
        recipe.setServings(servings);

        recipe.getIngredients().clear();
        for (int i = 0; i < ingredientNames.size(); i++) {
            if (ingredientNames.get(i) != null && !ingredientNames.get(i).isBlank()) {
                Ingredient ingredient = new Ingredient();
                ingredient.setName(ingredientNames.get(i));
                ingredient.setAmount(Double.parseDouble(ingredientAmounts.get(i)));
                ingredient.setUnit(Unit.valueOf(ingredientUnits.get(i)));
                recipe.addIngredient(ingredient);
            }
        }

        return Response.seeOther(URI.create("/recipes/" + recipe.getId() + ".html")).build();
    }

    @POST
    @Path("/recipes/{id}/delete")
    @Transactional
    public Response handleDelete(@PathParam("id") Long id) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            throw new NotFoundException("Recipe not found");
        }
        recipeRepository.delete(recipe);
        return Response.seeOther(URI.create("/index.html")).build();
    }
}
