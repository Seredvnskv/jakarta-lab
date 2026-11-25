package org.com.recipes.recipe.dto;

import java.util.List;

public record CreateRecipeDto(String cuisine, String title, boolean vegetarian, String difficulty,
                              int servings, int calories, List<String> ingredients) {
}
