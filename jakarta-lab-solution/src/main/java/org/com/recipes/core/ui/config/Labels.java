package org.com.recipes.core.ui.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Translates domain values (difficulty, cuisine name, continent) using resource bundle keys
 * in the form {@code <prefix>.<Value>} where the value is capitalized (first letter
 * upper case, the rest lower case), e.g. {@code difficulty.Easy}, {@code cuisine.Polish}.
 * Falls back to the original value when no translation exists.
 */
@Named
@ApplicationScoped
public class Labels {

    private static final String RECIPE_BUNDLE = "org.com.recipes.recipe.view.i18n.messages";
    private static final String CUISINE_BUNDLE = "org.com.recipes.cuisine.view.i18n.messages";

    public String difficulty(Object value) {
        return translate(RECIPE_BUNDLE, "difficulty.", value);
    }

    public String cuisine(Object value) {
        return translate(CUISINE_BUNDLE, "cuisine.", value);
    }

    public String continent(Object value) {
        return translate(CUISINE_BUNDLE, "continent.", value);
    }

    private String translate(String bundle, String prefix, Object value) {
        if (value == null || value.toString().isBlank()) {
            return "";
        }
        String text = value instanceof Enum<?> e ? e.name() : value.toString();
        try {
            Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return ResourceBundle.getBundle(bundle, locale, Thread.currentThread().getContextClassLoader())
                    .getString(prefix + capitalize(text));
        } catch (MissingResourceException e) {
            return text;
        }
    }

    private static String capitalize(String value) {
        return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
    }
}
