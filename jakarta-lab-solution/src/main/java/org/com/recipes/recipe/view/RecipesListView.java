package org.com.recipes.recipe.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.collection.UICollectionRepresentation;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.service.CuisineService;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.dto.RecipeFilterDto;
import org.com.recipes.recipe.entity.Difficulty;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.service.RecipeService;
import org.com.recipes.user.entity.id.UserId;
import org.com.recipes.user.service.UserService;

import java.io.Serializable;
import java.util.Collection;
import java.util.UUID;


@Named
@ViewScoped
@NoArgsConstructor
public class RecipesListView implements Serializable {
    private RecipeService recipeService;
    private UserService userService;
    private CuisineService cuisineService;
    private UICollectionRepresentation<RecipeDto> recipes;
    private Collection<CuisineDto> cuisines;

    @Getter
    private RecipeFilterDto filter = new RecipeFilterDto();

    @Inject
    public RecipesListView(RecipeService recipeService, UserService userService, CuisineService cuisineService) {
        this.recipeService = recipeService;
        this.userService = userService;
        this.cuisineService = cuisineService;
    }

    public Collection<CuisineDto> getCuisines() {
        if (cuisines == null) {
            cuisines = cuisineService.findAll().getCollection();
        }
        return cuisines;
    }

    public Difficulty[] getDifficulties() {
        return Difficulty.values();
    }

    public void filterAction() {
        recipes = null;
    }

    public void clearAction() {
        filter = new RecipeFilterDto();
        recipes = null;
    }

    public UICollectionRepresentation<RecipeDto> getRecipes() {
        if (recipes == null) {
            recipes = UICollectionRepresentation.of(recipeService.findAllByFilter(filter).getCollection());
        }
        return recipes;
    }

    public void deleteAction(String recipeId) {
        recipeService.delete(RecipeId.from(recipeId));
        recipes = null;
    }

    public boolean hasAvatar(String username) {
        return userService.hasAvatar(username);
    }

    public String provideModifiedUserId(String username) {
        UUID id = userService.findIdByUsername(username)
                .map(UserId::getId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return id.toString();
    }
}
