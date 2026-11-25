package org.com.recipes.cuisine.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.NoArgsConstructor;
import org.com.recipes.core.representation.collection.UICollectionRepresentation;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.cuisine.service.CuisineService;

import java.io.Serializable;

@Named
@ViewScoped
@NoArgsConstructor
public class CuisineListView implements Serializable {
    private CuisineService cuisineService;

    private UICollectionRepresentation<CuisineDto> cuisines;

    @Inject
    public CuisineListView(CuisineService cuisineService) {
        this.cuisineService = cuisineService;
    }

    public UICollectionRepresentation<CuisineDto> getCuisines() {
        if (cuisines == null) {
            cuisines = UICollectionRepresentation.of(cuisineService.findAll().getCollection());
        }
        return cuisines;
    }

    public void deleteAction(String cuisineId) {
        cuisineService.delete(CuisineId.from(cuisineId));
        cuisines = null;
    }
}
