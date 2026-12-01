package org.com.recipes.recipe.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.com.recipes.core.representation.collection.CollectionRepresentation;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.recipe.dto.CreateRecipeDto;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.dto.UpdateRecipeDto;
import org.com.recipes.recipe.entity.Difficulty;
import org.com.recipes.recipe.entity.Recipe;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.user.entity.User;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class RecipeMapper {

    public RecipeDto toDto(Recipe recipe) {
        return new RecipeDto(
                recipe.getId().getId().toString(),
                recipe.getCuisine().getId().getId().toString(),
                recipe.getAuthor().getId().getId().toString(),
                recipe.getTitle(),
                recipe.isVegetarian(),
                Difficulty.toString(recipe.getDifficulty()),
                recipe.getServings(),
                recipe.getCalories(),
                CollectionRepresentation.of(recipe.getIngredients() != null
                        ? List.copyOf(recipe.getIngredients())
                        : List.of()),
                recipe.getVersion(),
                recipe.getCreated(),
                recipe.getUpdated(),
                recipe.getModified()
        );
    }

    public Recipe toEntity(CreateRecipeDto dto, Cuisine cuisine, User author) {
        return Recipe.builder()
                .id(RecipeId.generate())
                .cuisine(cuisine)
                .author(author)
                .title(dto.title())
                .vegetarian(dto.vegetarian())
                .difficulty(Difficulty.from(dto.difficulty()))
                .servings(dto.servings())
                .calories(dto.calories())
                .ingredients(dto.ingredients())
                .build();
    }

    public void updateEntity(UpdateRecipeDto dto, Recipe recipe) {
        if (dto.title() != null) {
            recipe.setTitle(dto.title());
        }
        if (dto.vegetarian() != null) {
            recipe.setVegetarian(dto.vegetarian());
        }
        if (dto.difficulty() != null) {
            recipe.setDifficulty(Difficulty.from(dto.difficulty()));
        }
        if (dto.servings() != null) {
            recipe.setServings(dto.servings());
        }
        if (dto.calories() != null) {
            recipe.setCalories(dto.calories());
        }
        if (dto.ingredients() != null) {
            recipe.setIngredients(new ArrayList<>(dto.ingredients()));
        }
    }
}
