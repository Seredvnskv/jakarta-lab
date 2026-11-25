package org.com.recipes.recipe.dto;

import org.com.recipes.core.representation.collection.CollectionRepresentation;

public record RecipeDto(String id, String cuisine, String author, String title, boolean vegetarian, String difficulty,
                        int servings, int calories, CollectionRepresentation<String> ingredients) {
}
