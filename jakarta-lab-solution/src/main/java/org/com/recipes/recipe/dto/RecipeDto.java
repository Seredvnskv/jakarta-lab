package org.com.recipes.recipe.dto;

import org.com.recipes.core.representation.collection.CollectionRepresentation;

import java.io.Serializable;
import java.time.LocalDateTime;

public record RecipeDto(String id, String cuisine, String author, String title, boolean vegetarian, String difficulty,
                        int servings, int calories, CollectionRepresentation<String> ingredients,
                        int version, LocalDateTime created, LocalDateTime updated, String modified) implements Serializable {
}
