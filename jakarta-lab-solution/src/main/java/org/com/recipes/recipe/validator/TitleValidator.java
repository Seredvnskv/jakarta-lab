package org.com.recipes.recipe.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class TitleValidator implements ConstraintValidator<ValidTitle, String> {

    private final Pattern special = Pattern.compile ("[!@#$%&*()_+=|<>?{}\\[\\]~-]");
    private int maxLength;
    private int minLength;

    @Override
    public void initialize(ValidTitle constraintAnnotation) {
        maxLength = constraintAnnotation.maxLength();
        minLength = constraintAnnotation.minLength();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // null is handled by @NotBlank / @NotNull (Bean Validation convention)
        }
        return !value.isBlank() && value.length() <= maxLength && value.length() >= minLength
                && Character.isUpperCase(value.charAt(0)) && !special.matcher(value).find();
    }
}
