package org.com.recipes.recipe.repository;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.repository.RepositoryInterface;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.recipe.entity.Recipe;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.user.entity.User;

import java.util.Collection;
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
        return em.createQuery("select r from Recipe r", Recipe.class).getResultList();
    }

    public Collection<Recipe> findAllByAuthor(User author) {
        return em.createQuery("select r from Recipe r where r.author = :author", Recipe.class)
                .setParameter("author", author)
                .getResultList();
    }

    public Collection<Recipe> findAllByCuisine(Cuisine cuisine) {
        return em.createQuery("select r from Recipe r where r.cuisine = :cuisine", Recipe.class)
                .setParameter("cuisine", cuisine)
                .getResultList();
    }

    public Collection<Recipe> findAllByCuisineAndAuthor(Cuisine cuisine, User author) {
        return em.createQuery("select r from Recipe r where r.cuisine = :cuisine and r.author = :author", Recipe.class)
                .setParameter("cuisine", cuisine)
                .setParameter("author", author)
                .getResultList();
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
        return em.merge(recipe);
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
}
