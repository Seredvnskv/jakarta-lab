package org.com.recipes.recipe.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.com.recipes.recipe.validator.ValidTitle;
import org.com.recipes.core.exception.impl.ConflictException;
import org.com.recipes.core.exception.impl.NotFoundException;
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
    @ValidTitle
    private String title;
    private boolean vegetarian;
    private String difficulty;
    @Min(1)
    @Max(20)
    private int servings;
    @Min(1)
    @Max(5000)
    private int calories;
    private String ingredients;
    private int version;

    private RecipeDto conflict;

    @Inject
    public RecipeEdit(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    public List<String> getDifficulties() {
        return List.of("Easy", "Medium", "Hard");
    }

    public void init() {
        fillForm(loadRecipe());
    }

    public String saveAction() {
        UpdateRecipeDto dto = new UpdateRecipeDto(null, null, title, vegetarian, difficulty,
                servings, calories, parseIngredients(), version);
        try {
            recipeService.update(RecipeId.from(id), dto);
            return "/recipes/recipeView?faces-redirect=true&id=" + id;
        } catch (ConflictException e) {
            conflict = loadRecipe();
            throw e; // reported in globalMessages by DomainExceptionHandler
        }
    }

    public String overwriteAction() {
        if (conflict != null) {
            version = conflict.version();
        }
        conflict = null;
        return saveAction();
    }

    public boolean isConflictDetected() {
        return conflict != null;
    }

    public void loadAction() {
        fillForm(conflict);
        this.conflict = null;
    }

    private RecipeDto loadRecipe() {
        return recipeService.find(RecipeId.from(id))
                .orElseThrow(() -> new NotFoundException("Recipe " + id + " not found"));
    }

    private void fillForm(RecipeDto recipe) {
        title = recipe.title();
        vegetarian = recipe.vegetarian();
        difficulty = recipe.difficulty();
        servings = recipe.servings();
        calories = recipe.calories();
        ingredients = String.join("\n", recipe.ingredients().getCollection());
        version = recipe.version();
    }

    private List<String> parseIngredients() {
        return Arrays.stream(ingredients.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }
}
