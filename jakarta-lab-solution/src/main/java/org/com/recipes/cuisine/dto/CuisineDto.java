package org.com.recipes.cuisine.dto;

import java.io.Serializable;

public record CuisineDto(String id, String name, String continent, boolean spicy) implements Serializable {
}
