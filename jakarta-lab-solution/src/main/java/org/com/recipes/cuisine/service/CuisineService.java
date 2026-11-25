package org.com.recipes.cuisine.service;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.ForbiddenException;
import org.com.recipes.core.exception.impl.InvalidArgumentException;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.collection.CollectionRepresentation;
import org.com.recipes.core.security.CurrentUser;
import org.com.recipes.cuisine.dto.CreateCuisineDto;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.dto.UpdateCuisineDto;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.cuisine.mapper.CuisineMapper;
import org.com.recipes.cuisine.repository.CuisineRepository;

import java.util.Optional;

@ApplicationScoped
@Transactional
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class CuisineService {

    private final CuisineRepository cuisineRepository;
    private final CuisineMapper cuisineMapper;
    private final CurrentUser currentUser;

    @Inject
    public CuisineService(CuisineRepository cuisineRepository, CuisineMapper cuisineMapper, CurrentUser currentUser) {
        this.cuisineRepository = cuisineRepository;
        this.cuisineMapper = cuisineMapper;
        this.currentUser = currentUser;
    }

    public CollectionRepresentation<CuisineDto> findAll() {
        return CollectionRepresentation.of(cuisineRepository.findAll().stream().map(cuisineMapper::toDto).toList());
    }

    public Optional<CuisineDto> find(CuisineId id) {
        return cuisineRepository.findById(id).map(cuisineMapper::toDto);
    }

    public CuisineDto create(CreateCuisineDto dto) {
        requireAdmin();
        if (dto == null) {
            throw new InvalidArgumentException("Provided cuisine is invalid");
        }
        Cuisine cuisine = cuisineMapper.toEntity(dto);
        return cuisineMapper.toDto(cuisineRepository.save(cuisine));
    }

    public CuisineDto update(CuisineId id, UpdateCuisineDto dto) {
        requireAdmin();
        if (dto == null) {
            throw new InvalidArgumentException("Provided cuisine is invalid");
        }

        Cuisine cuisine = cuisineRepository.findById(id).orElseThrow(() -> new NotFoundException("Cuisine with id " + id + " not found"));
        cuisineMapper.updateEntity(dto, cuisine);
        return cuisineMapper.toDto(cuisineRepository.update(cuisine));
    }

    public void delete(CuisineId id) {
        requireAdmin();
        cuisineRepository.delete(id);
    }

    private void requireAdmin() {
        if (!currentUser.isAdmin()) {
            throw new ForbiddenException("Only an admin can add, change or delete cuisines");
        }
    }
}
