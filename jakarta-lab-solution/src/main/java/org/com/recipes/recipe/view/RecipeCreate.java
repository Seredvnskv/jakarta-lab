package org.com.recipes.recipe.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.com.recipes.recipe.validator.ValidTitle;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.service.CuisineService;
import org.com.recipes.recipe.dto.CreateRecipeDto;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.service.RecipeService;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Named
@ViewScoped
@NoArgsConstructor
@Getter
@Setter
public class RecipeCreate implements Serializable {
    private RecipeService recipeService;
    private CuisineService cuisineService;

    private CuisineDto cuisine;
    @ValidTitle
    private String title;
    private boolean vegetarian;
    private String difficulty = "Easy";
    @NotNull
    @Min(1)
    @Max(20)
    private Integer servings;
    @NotNull
    @Min(1)
    @Max(5000)
    private Integer calories;
    private String ingredients;

    private Collection<CuisineDto> cuisines;

    @Inject
    public RecipeCreate(RecipeService recipeService, CuisineService cuisineService) {
        this.recipeService = recipeService;
        this.cuisineService = cuisineService;
    }

    public Collection<CuisineDto> getCuisines() {
        if (cuisines == null) {
            cuisines = cuisineService.findAll().getCollection();
        }
        return cuisines;
    }

    public List<String> getDifficulties() {
        return List.of("Easy", "Medium", "Hard");
    }

    public String saveAction() {
        List<String> ingredientList = ingredients == null ? List.of() : Arrays.stream(ingredients.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
        RecipeDto created = recipeService.create(
                new CreateRecipeDto(cuisine.id(), title, vegetarian, difficulty, servings, calories, ingredientList));
        return "/recipes/recipeView?faces-redirect=true&id=" + created.id();
    }
}
