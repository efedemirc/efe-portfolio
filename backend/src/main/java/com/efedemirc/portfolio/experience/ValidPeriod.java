package com.efedemirc.portfolio.experience;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;

/** Checks both dates and reports each problem on the field where the admin can fix it. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPeriod.Validator.class)
@interface ValidPeriod {

    String message() default "is not a valid period";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidPeriod, ExperienceRequest> {

        private static final int FIRST_YEAR = 1900;
        private static final int LAST_YEAR = 2100;

        @Override
        public boolean isValid(ExperienceRequest request, ConstraintValidatorContext context) {
            context.disableDefaultConstraintViolation();
            LocalDate start = request.startDate();
            LocalDate end = request.endDate();
            boolean valid = hasRealisticYear(start, "startDate", context) & hasRealisticYear(end, "endDate", context);
            if (valid && start != null && end != null && end.isBefore(start)) {
                report("must not be before the start date", "endDate", context);
                return false;
            }
            return valid;
        }

        private static boolean hasRealisticYear(LocalDate date, String field, ConstraintValidatorContext context) {
            if (date == null || date.getYear() >= FIRST_YEAR && date.getYear() <= LAST_YEAR) {
                return true;
            }
            report("must be between the years " + FIRST_YEAR + " and " + LAST_YEAR, field, context);
            return false;
        }

        private static void report(String message, String field, ConstraintValidatorContext context) {
            context.buildConstraintViolationWithTemplate(message).addPropertyNode(field).addConstraintViolation();
        }
    }
}
