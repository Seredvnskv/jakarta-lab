package org.com.recipes.cuisine.entity.id;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.com.recipes.core.representation.repository.EntityId;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CuisineId extends EntityId implements Serializable {
    private CuisineId(UUID id) {
        super(id);
    }

    public static CuisineId of(UUID id) {
        return new CuisineId(id);
    }

    public static CuisineId from(String value) {
        return new CuisineId(parse(value));
    }

    public static CuisineId generate() {
        return new CuisineId(UUID.randomUUID());
    }
}
