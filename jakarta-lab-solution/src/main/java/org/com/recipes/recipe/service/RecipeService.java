package org.com.recipes.recipe.service;

import jakarta.enterprise.inject.spi.CDI;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.com.recipes.core.domain.interceptor.Logged;
import org.com.recipes.core.domain.interceptor.LoggingActions;
import org.com.recipes.core.exception.impl.ConflictException;
import org.com.recipes.core.exception.impl.ForbiddenException;
import org.com.recipes.core.exception.impl.InvalidArgumentException;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.collection.CollectionRepresentation;
import org.com.recipes.core.security.CurrentUser;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.cuisine.repository.CuisineRepository;
import org.com.recipes.recipe.dto.CreateRecipeDto;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.dto.RecipeFilterDto;
import org.com.recipes.recipe.dto.UpdateRecipeDto;
import org.com.recipes.recipe.entity.Recipe;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.mapper.RecipeMapper;
import org.com.recipes.recipe.repository.RecipeRepository;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.entity.id.UserId;
import org.com.recipes.user.repository.UserRepository;

import java.util.Collection;
import java.util.Optional;

@ApplicationScoped
@Transactional
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CuisineRepository cuisineRepository;
    private final UserRepository userRepository;
    private final RecipeMapper recipeMapper;
    private final CurrentUser currentUser;

    @Inject
    public RecipeService(RecipeRepository recipeRepository, CuisineRepository cuisineRepository, UserRepository userRepository,
                         RecipeMapper recipeMapper, CurrentUser currentUser) {
        this.recipeRepository = recipeRepository;
        this.cuisineRepository = cuisineRepository;
        this.userRepository = userRepository;
        this.recipeMapper = recipeMapper;
        this.currentUser = currentUser;
    }

    public CollectionRepresentation<RecipeDto> findAll() {
        Collection<Recipe> recipes = currentUser.isAdmin()
                ? recipeRepository.findAll()
                : recipeRepository.findAllByAuthor(currentUser.get());
        return CollectionRepresentation.of(recipes.stream().map(recipeMapper::toDto).toList());
    }

    public CollectionRepresentation<RecipeDto> findAllByFilter(RecipeFilterDto filterDto) {
        Collection<Recipe> recipes = currentUser.isAdmin()
                ? recipeRepository.findFilteredRecipes(filterDto, null)
                : recipeRepository.findFilteredRecipes(filterDto, currentUser.get());
        return CollectionRepresentation.of(recipes.stream().map(recipeMapper::toDto).toList());
    }

    public CollectionRepresentation<RecipeDto> findAllByCuisine(CuisineId cuisineId) {
        Cuisine cuisine = findCuisine(cuisineId);
        Collection<Recipe> recipes = currentUser.isAdmin()
                ? recipeRepository.findAllByCuisine(cuisine)
                : recipeRepository.findAllByCuisineAndAuthor(cuisine, currentUser.get());
        return CollectionRepresentation.of(recipes.stream().map(recipeMapper::toDto).toList());
    }

    public Optional<RecipeDto> find(RecipeId id) {
        return recipeRepository.findById(id).map(this::checkAccess).map(recipeMapper::toDto);
    }

    @Logged(LoggingActions.Create)
    public RecipeDto create(CreateRecipeDto dto) {
        return create(dto, currentUser.get());
    }

    @Logged(LoggingActions.Create)
    public RecipeDto create(CreateRecipeDto dto, UserId authorId) {
        if (!currentUser.isAdmin()) {
            throw new ForbiddenException("Only an admin can create recipes for other users");
        }
        return create(dto, findAuthor(authorId));
    }

    private RecipeDto create(CreateRecipeDto dto, User author) {
        if (dto == null) {
            throw new InvalidArgumentException("Provided recipe is invalid");
        }
        Cuisine cuisine = findCuisine(CuisineId.from(dto.cuisine()));
        Recipe recipe = recipeMapper.toEntity(dto, cuisine, author);
        recipe.setModified(currentUser.get().getUsername());
        return recipeMapper.toDto(recipeRepository.save(recipe));
    }

    @Logged(LoggingActions.Update)
    public RecipeDto update(RecipeId id, UpdateRecipeDto dto) {
        if (dto == null) {
            throw new InvalidArgumentException("Provided recipe is invalid");
        }
        Recipe recipe = checkAccess(findRecipe(id));
        if (dto.version() != null && recipe.getVersion() != dto.version()) {
            throw new ConflictException("Recipe " + id + " was modified by someone else");
        }
        if (dto.author() != null && !currentUser.isAdmin()) {
            throw new ForbiddenException("Only an admin can change the author of a recipe");
        }
        recipe.setModified(currentUser.get().getUsername());
        recipeMapper.updateEntity(dto, recipe);
        if (dto.cuisine() != null) {
            recipe.setCuisine(findCuisine(CuisineId.from(dto.cuisine())));
        }
        if (dto.author() != null) {
            recipe.setAuthor(findAuthor(UserId.from(dto.author())));
        }
        return recipeMapper.toDto(recipeRepository.update(recipe));
    }

    @Logged(LoggingActions.Delete)
    public void delete(RecipeId id) {
        checkAccess(findRecipe(id));
        recipeRepository.delete(id);
    }

    private Recipe checkAccess(Recipe recipe) {
        if (!currentUser.isAdmin() && !recipe.getAuthor().equals(currentUser.get())) {
            throw new ForbiddenException("Recipe with id " + recipe.getId() + " belongs to another user");
        }
        return recipe;
    }

    private Recipe findRecipe(RecipeId id) {
        return recipeRepository.findById(id).orElseThrow(() -> new NotFoundException("Recipe with id " + id + " not found"));
    }

    private Cuisine findCuisine(CuisineId id) {
        return cuisineRepository.findById(id).orElseThrow(() -> new NotFoundException("Cuisine with id " + id + " not found"));
    }

    private User findAuthor(UserId id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }
}
