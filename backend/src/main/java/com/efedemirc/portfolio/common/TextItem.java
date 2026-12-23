package com.efedemirc.portfolio.common;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** One item of a list that is stored one per line, so a line break inside it would split it. */
@Target(ElementType.TYPE_USE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TextItem.Validator.class)
public @interface TextItem {

    String message() default "must be a single line of text";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<TextItem, String> {

        @Override
        public boolean isValid(String item, ConstraintValidatorContext context) {
            return item != null && !item.isBlank() && item.lines().count() == 1;
        }
    }
}
