package org.com.recipes.cuisine.repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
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
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Cuisine> query = builder.createQuery(Cuisine.class);
        Root<Cuisine> root = query.from(Cuisine.class);
        query.select(root);
        return em.createQuery(query).getResultList();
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
