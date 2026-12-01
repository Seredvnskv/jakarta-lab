package org.com.recipes.recipe.dto;

import java.util.List;

public record UpdateRecipeDto(String cuisine, String author, String title, Boolean vegetarian, String difficulty,
                              Integer servings, Integer calories, List<String> ingredients, Integer version) {
}
