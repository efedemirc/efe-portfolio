package com.efedemirc.portfolio.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class InputTextTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " \n\t", "\u00a0", "\u200b", "\u2003", "\u0000"})
    void textWithoutVisibleCharactersIsNoValue(String text) {
        assertThat(InputText.clean(text)).isNull();
    }

    @Test
    void removesSurroundingSpaceAndInvisibleCharactersButKeepsLineBreaks() {
        assertThat(InputText.clean("\u00a0 Efe\u0000 \u015e\u0131k\n\tline two\u200b ")).isEqualTo("Efe \u015e\u0131k\n\tline two");
    }
}
