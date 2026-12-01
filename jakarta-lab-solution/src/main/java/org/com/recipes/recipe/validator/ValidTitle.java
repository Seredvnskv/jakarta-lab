package org.com.recipes.recipe.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TitleValidator.class)
@Documented
public @interface ValidTitle {
    String message() default "{validation.title}";
    int maxLength() default 25;
    int minLength() default 3;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
