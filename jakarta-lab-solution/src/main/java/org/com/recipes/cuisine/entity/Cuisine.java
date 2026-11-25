package org.com.recipes.cuisine.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.recipe.entity.Recipe;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "cuisines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cuisine {

    @EmbeddedId
    @EqualsAndHashCode.Include
    private CuisineId id;

    @NotNull
    private Continent continent;

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    private boolean spicy;

    @OneToMany(mappedBy = "cuisine", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private Set<Recipe> recipes = new HashSet<>();
}
