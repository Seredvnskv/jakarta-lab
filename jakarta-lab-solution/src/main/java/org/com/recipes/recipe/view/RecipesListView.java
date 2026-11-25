package org.com.recipes.recipe.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.NoArgsConstructor;
import org.com.recipes.core.representation.collection.UICollectionRepresentation;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.service.RecipeService;

import java.io.Serializable;


@Named
@ViewScoped
@NoArgsConstructor
public class RecipesListView implements Serializable {
    private RecipeService recipeService;

    private UICollectionRepresentation<RecipeDto> recipes;

    @Inject
    public RecipesListView(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    public UICollectionRepresentation<RecipeDto> getRecipes() {
        if (recipes == null) {
            recipes = UICollectionRepresentation.of(recipeService.findAll().getCollection());
        }
        return recipes;
    }

    public void deleteAction(String recipeId) {
        recipeService.delete(RecipeId.from(recipeId));
        recipes = null;
    }
}
