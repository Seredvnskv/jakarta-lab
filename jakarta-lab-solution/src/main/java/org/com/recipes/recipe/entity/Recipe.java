package org.com.recipes.recipe.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.com.recipes.cuisine.entity.Cuisine;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.user.entity.User;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Recipe {

    @EmbeddedId
    @EqualsAndHashCode.Include
    private RecipeId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuisine_id", referencedColumnName = "id")
    @NotNull
    private Cuisine cuisine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", referencedColumnName = "id")
    @NotNull
    private User author;

    @NotBlank
    @Size(min = 3, max = 200)
    private String title;

    private boolean vegetarian;

    @NotNull
    private Difficulty difficulty;

    @Min(1)
    @Max(20)
    private int servings;

    @Min(1)
    @Max(5000)
    private int calories;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_ingredients", joinColumns = @JoinColumn(name = "recipe_id", referencedColumnName = "id"))
    @Builder.Default
    private List<String> ingredients = new ArrayList<>();
}
