package org.com.recipes.user.entity;

public enum Role {
    USER,
    ADMIN;

    public static Role from(String value) {
        try {
            return Role.valueOf(value.toUpperCase());
        }
        catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid role value: " + value);
        }
    }

    public static String toString(Role role) {
        String name = role.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
}
