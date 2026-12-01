package org.com.recipes.recipe.view;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.service.RecipeService;

@Named
@RequestScoped
@NoArgsConstructor
public class RecipeView {
    private RecipeService recipeService;

    @Getter
    @Setter
    private String id;

    @Getter
    private RecipeDto recipe;

    @Inject
    public RecipeView(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    public void init() {
        recipe = recipeService.find(RecipeId.from(id)).orElseThrow(() -> new NotFoundException("Recipe with id " + id + " not found"));
    }
}
