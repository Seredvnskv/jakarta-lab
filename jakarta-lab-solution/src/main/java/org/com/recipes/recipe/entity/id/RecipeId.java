package org.com.recipes.recipe.entity.id;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.com.recipes.core.representation.repository.EntityId;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecipeId extends EntityId implements Serializable {
    private RecipeId(UUID id) {
        super(id);
    }

    public static RecipeId of(UUID id) {
        return new RecipeId(id);
    }

    public static RecipeId from(String value) {
        return new RecipeId(parse(value));
    }

    public static RecipeId generate() {
        return new RecipeId(UUID.randomUUID());
    }
}
