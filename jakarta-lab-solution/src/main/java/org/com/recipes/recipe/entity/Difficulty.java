package org.com.recipes.recipe.entity;

public enum Difficulty {
    EASY,
    MEDIUM,
    HARD;

    public static Difficulty from(String value) {
        try {
            return Difficulty.valueOf(value.toUpperCase());
        }
        catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid difficulty value: " + value);
        }
    }

    public static String toString(Difficulty difficulty) {
        String name = difficulty.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
}
