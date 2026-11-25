package org.com.recipes.cuisine.entity;

public enum Continent {
    ASIA,
    AFRICA,
    AMERICA,
    EUROPE,
    OCEANIA;

    public static Continent from(String value) {
        try {
            return Continent.valueOf(value.toUpperCase());
        }
        catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid continent value: " + value);
        }
    }

    public static String toString(Continent continent) {
        String name = continent.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
}
