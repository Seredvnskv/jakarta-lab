package org.com.recipes.recipe.repository;

import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.ConflictException;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.repository.RepositoryInterface;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.recipe.dto.RecipeFilterDto;
import org.com.recipes.recipe.entity.Recipe;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.user.entity.User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class RecipeRepository implements RepositoryInterface<RecipeId, Recipe> {

    private EntityManager em;

    @Inject
    public RecipeRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Collection<Recipe> findAll() {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Recipe> query = builder.createQuery(Recipe.class);
        Root<Recipe> root = query.from(Recipe.class);
        query.select(root);
        return em.createQuery(query).getResultList();
    }

    public Collection<Recipe> findAllByAuthor(User author) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Recipe> query = builder.createQuery(Recipe.class);
        Root<Recipe> root = query.from(Recipe.class);
        query.select(root).where(builder.equal(root.get("author"), author));
        return em.createQuery(query).getResultList();
    }

    public Collection<Recipe> findAllByCuisine(Cuisine cuisine) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Recipe> query = builder.createQuery(Recipe.class);
        Root<Recipe> root = query.from(Recipe.class);
        query.select(root).where(builder.equal(root.get("cuisine"), cuisine));
        return em.createQuery(query).getResultList();
    }

    public Collection<Recipe> findAllByCuisineAndAuthor(Cuisine cuisine, User author) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Recipe> query = builder.createQuery(Recipe.class);
        Root<Recipe> root = query.from(Recipe.class);
        query.select(root).where(builder.equal(root.get("cuisine"), cuisine), builder.equal(root.get("author"), author));
        return em.createQuery(query).getResultList();
    }

    @Override
    public Optional<Recipe> findById(RecipeId id) {
        return Optional.ofNullable(em.find(Recipe.class, id));
    }

    @Override
    @Transactional
    public Recipe save(Recipe recipe) {
        return em.merge(recipe);
    }

    @Override
    @Transactional
    public Recipe update(Recipe recipe) {
        try {
            Recipe r = em.merge(recipe);
            em.flush();
            return r;
        } catch (OptimisticLockException e) {
            throw new ConflictException("Recipe " + recipe.getId() + " was modified by someone else");
        }

    }

    @Override
    @Transactional
    public void delete(RecipeId id) {
        Recipe r = em.find(Recipe.class, id);
        if (r != null) {
            em.remove(r);
        }
        else {
            throw new NotFoundException("Recipe with id " + id + " not found");
        }
    }

    public Collection<Recipe> findFilteredRecipes(RecipeFilterDto filterDto, User author) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Recipe> query = builder.createQuery(Recipe.class);
        Root<Recipe> root = query.from(Recipe.class);
        List<Predicate> predicates = new ArrayList<>();
        if (author != null) predicates.add(builder.equal(root.get("author"), author));
        if (filterDto.getTitle() != null && !filterDto.getTitle().isBlank()) predicates.add(builder.like(builder.lower(root.get("title")), "%" + filterDto.getTitle().toLowerCase() + "%"));
        if (filterDto.getCuisine() != null && !filterDto.getCuisine().isBlank()) predicates.add(builder.equal(root.get("cuisine").get("id"), CuisineId.from(filterDto.getCuisine())));
        if (filterDto.getVegetarian() != null) predicates.add(builder.equal(root.get("vegetarian"), filterDto.getVegetarian()));
        if (filterDto.getDifficulty() != null) predicates.add(builder.equal(root.get("difficulty"), filterDto.getDifficulty()));
        if (filterDto.getServings() != null)  predicates.add(builder.equal(root.get("servings"), filterDto.getServings()));
        if (filterDto.getCalories() != null)  predicates.add(builder.equal(root.get("calories"), filterDto.getCalories()));
        query.select(root).where(predicates.toArray(Predicate[]::new));
        return em.createQuery(query).getResultList();
    }
}
