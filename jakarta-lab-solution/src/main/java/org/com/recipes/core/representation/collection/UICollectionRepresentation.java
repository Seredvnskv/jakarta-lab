package org.com.recipes.core.representation.collection;

import lombok.Getter;

import java.util.Collection;

@Getter
public final class UICollectionRepresentation<T> {
    private final Collection<T> collection;

    private UICollectionRepresentation(Collection<T> collection) {
        this.collection = collection;
    }

    public static <T> UICollectionRepresentation<T> of(Collection<T> collection) {
        return new UICollectionRepresentation<>(collection);
    }
}
