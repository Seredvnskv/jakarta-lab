package org.com.recipes.core.representation.repository;

import java.util.Collection;
import java.util.Optional;

public interface RepositoryInterface<I, E> {
    Collection<E> findAll();
    Optional<E> findById(I id);
    E save(E entity);
    E update(E entity);
    void delete(I id);
}
