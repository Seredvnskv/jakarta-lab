package org.com.recipes.cuisine.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.com.recipes.cuisine.dto.CreateCuisineDto;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.entity.Continent;
import org.com.recipes.cuisine.service.CuisineService;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

@Named
@ViewScoped
@NoArgsConstructor
@Getter
@Setter
public class CuisineCreate implements Serializable {
    private CuisineService cuisineService;

    private String name;
    private String continent = "Europe";
    private boolean spicy;

    @Inject
    public CuisineCreate(CuisineService cuisineService) {
        this.cuisineService = cuisineService;
    }

    public List<String> getContinents() {
        return Arrays.stream(Continent.values()).map(c -> Continent.toString(c)).toList();
    }

    public String saveAction() {
        CuisineDto created = cuisineService.create(new CreateCuisineDto(name, continent, spicy));
        return "/cuisines/cuisineView?faces-redirect=true&id=" + created.id();
    }
}
