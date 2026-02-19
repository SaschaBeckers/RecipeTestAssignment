package de.fairsource.recipes.control;

import de.fairsource.recipes.entity.Recipe;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RecipeRepository implements PanacheRepository<Recipe> {

    public boolean existsByTitle(String title) {
        return count("title", title) > 0;
    }

    public boolean existsByTitleAndIdNot(String title, Long id) {
        return count("title = ?1 and id != ?2", title, id) > 0;
    }
}
