package com.efedemirc.portfolio.common;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class HttpsLinkTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private record Link(@HttpsLink(host = "github.com") String url) {
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"https://github.com/efedemirc", "https://www.github.com/efedemirc", "https://GitHub.com"})
    void acceptsLinksToTheSite(String url) {
        assertThat(VALIDATOR.validate(new Link(url))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "javascript:alert(1)", "javascript://github.com/%0Aalert(1)", "http://github.com/efedemirc",
            "https://github.com.evil.example", "https://github.com@evil.example", "https://user@github.com",
            "https://evilgithub.com", "https:///github.com", "//github.com", "github.com", "https://github.com/a b"})
    void rejectsEverythingElse(String url) {
        assertThat(VALIDATOR.validate(new Link(url))).hasSize(1);
    }
}
