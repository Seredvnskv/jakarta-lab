package org.com.recipes.cuisine.repository;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.repository.RepositoryInterface;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.cuisine.entity.id.CuisineId;

import java.util.Collection;
import java.util.Optional;

@ApplicationScoped
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class CuisineRepository implements RepositoryInterface<CuisineId, Cuisine> {

    private EntityManager em;

    @Inject
    public CuisineRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Collection<Cuisine> findAll() {
        return em.createQuery("SELECT c FROM Cuisine c", Cuisine.class).getResultList();
    }

    @Override
    public Optional<Cuisine> findById(CuisineId id) {
        return Optional.ofNullable(em.find(Cuisine.class, id));
    }

    @Override
    @Transactional
    public Cuisine save(Cuisine cuisine) {
        return em.merge(cuisine);
    }

    @Override
    @Transactional
    public Cuisine update(Cuisine cuisine) {
        return em.merge(cuisine);
    }

    @Override
    @Transactional
    public void delete(CuisineId id) {
        Cuisine c = em.find(Cuisine.class, id);
        if (c != null) {
            em.remove(c);
        }
        else {
            throw new NotFoundException("Cuisine with id " + id + " not found");
        }
    }
}
