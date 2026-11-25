package org.com.recipes.cuisine.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.com.recipes.cuisine.dto.CreateCuisineDto;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.dto.UpdateCuisineDto;
import org.com.recipes.cuisine.entity.Continent;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.cuisine.entity.id.CuisineId;

@ApplicationScoped
public class CuisineMapper {

    public CuisineDto toDto(Cuisine cuisine) {
        return new CuisineDto(
                cuisine.getId().getId().toString(),
                cuisine.getName(),
                Continent.toString(cuisine.getContinent()),
                cuisine.isSpicy()
        );
    }

    public Cuisine toEntity(CreateCuisineDto dto) {
        return Cuisine.builder()
                .id(CuisineId.generate())
                .name(dto.name())
                .continent(Continent.from(dto.continent()))
                .spicy(dto.spicy())
                .build();
    }

    public void updateEntity(UpdateCuisineDto dto, Cuisine cuisine) {
        if (dto.name() != null) {
            cuisine.setName(dto.name());
        }
        if (dto.continent() != null) {
            cuisine.setContinent(Continent.from(dto.continent()));
        }
        if (dto.spicy() != null) {
            cuisine.setSpicy(dto.spicy());
        }
    }
}
