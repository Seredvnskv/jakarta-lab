package org.com.recipes.cuisine.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.collection.UICollectionRepresentation;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.cuisine.service.CuisineService;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.service.RecipeService;

import java.io.Serializable;

@Named
@ViewScoped
@NoArgsConstructor
public class CuisineView implements Serializable {
    private CuisineService cuisineService;
    private RecipeService recipeService;

    @Getter
    @Setter
    private String id;

    @Getter
    private CuisineDto cuisine;

    private UICollectionRepresentation<RecipeDto> recipes;

    @Inject
    public CuisineView(CuisineService cuisineService, RecipeService recipeService) {
        this.cuisineService = cuisineService;
        this.recipeService = recipeService;
    }

    public void init() {
        cuisine = cuisineService.find(CuisineId.from(id)).orElseThrow(() -> new NotFoundException("Cuisine with id " + id + " not found"));
    }

    public UICollectionRepresentation<RecipeDto> getRecipes() {
        if (recipes == null && cuisine != null) {
            recipes = UICollectionRepresentation.of(recipeService.findAllByCuisine(CuisineId.from(id)).getCollection());
        }
        return recipes;
    }

    public void deleteRecipeAction(String recipeId) {
        recipeService.delete(RecipeId.from(recipeId));
        recipes = null;
    }
}
