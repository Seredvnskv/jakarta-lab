package org.com.recipes.user.entity.id;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.com.recipes.core.representation.repository.EntityId;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserId extends EntityId implements Serializable {
    private UserId(UUID id) {
        super(id);
    }

    public static UserId of(UUID id) {
        return new UserId(id);
    }

    public static UserId from(String value) {
        return new UserId(parse(value));
    }

    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }
}
