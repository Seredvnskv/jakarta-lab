package org.com.recipes.recipe.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.com.recipes.core.ui.FacesErrors;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.dto.UpdateRecipeDto;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.service.RecipeService;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

@Named
@ViewScoped
@NoArgsConstructor
@Getter
@Setter
public class RecipeEdit implements Serializable {
    private RecipeService recipeService;

    private String id;

    private String title;
    private boolean vegetarian;
    private String difficulty;
    private int servings;
    private int calories;
    private String ingredients;

    @Inject
    public RecipeEdit(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    public List<String> getDifficulties() {
        return List.of("Easy", "Medium", "Hard");
    }

    public void init() {
        RecipeDto recipe = FacesErrors.loadOrSendError(() -> recipeService.find(RecipeId.from(id)).orElse(null));
        if (recipe != null) {
            title = recipe.title();
            vegetarian = recipe.vegetarian();
            difficulty = recipe.difficulty();
            servings = recipe.servings();
            calories = recipe.calories();
            ingredients = String.join("\n", recipe.ingredients().getCollection());
        }
    }

    public String saveAction() {
        List<String> ingredientList = Arrays.stream(ingredients.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
        recipeService.update(RecipeId.from(id),
                new UpdateRecipeDto(null, null, title, vegetarian, difficulty, servings, calories, ingredientList));
        return "/recipes/recipeView?faces-redirect=true&id=" + id;
    }
}
