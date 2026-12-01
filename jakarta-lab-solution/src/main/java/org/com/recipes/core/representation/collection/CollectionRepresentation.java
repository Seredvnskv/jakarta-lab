package org.com.recipes.core.representation.collection;

import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;

@Getter
public final class CollectionRepresentation<T> implements Serializable {
    private final Collection<T> collection;
    private final int size;
    private final LocalDateTime time;

    private CollectionRepresentation(Collection<T> collection) {
        this.collection = collection;
        this.size = collection.size();
        this.time = LocalDateTime.now();
    }

    public static <T> CollectionRepresentation<T> of(Collection<T> collection) {
        return new CollectionRepresentation<>(collection);
    }
}
