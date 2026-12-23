package com.efedemirc.portfolio.common;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * An https link to one site or its subdomains. The value ends up in a link on the public page,
 * so something like "javascript:..." must never be stored. Null is valid.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = HttpsLink.Validator.class)
public @interface HttpsLink {

    String host();

    String message() default "must be an https link to {host}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<HttpsLink, String> {

        private String allowedHost;

        @Override
        public void initialize(HttpsLink link) {
            allowedHost = link.host();
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null) {
                return true;
            }
            try {
                URI uri = new URI(value);
                if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) {
                    return false;
                }
                String host = uri.getHost().toLowerCase(Locale.ROOT);
                return host.equals(allowedHost) || host.endsWith("." + allowedHost);
            } catch (URISyntaxException notALink) {
                return false;
            }
        }
    }
}
