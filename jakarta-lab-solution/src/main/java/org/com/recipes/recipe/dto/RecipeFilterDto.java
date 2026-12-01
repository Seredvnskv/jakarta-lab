package org.com.recipes.recipe.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.com.recipes.recipe.entity.Difficulty;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class RecipeFilterDto implements Serializable {
    private String title;
    private String cuisine;
    private Boolean vegetarian;
    private Difficulty difficulty;
    private Integer servings;
    private Integer calories;
}
