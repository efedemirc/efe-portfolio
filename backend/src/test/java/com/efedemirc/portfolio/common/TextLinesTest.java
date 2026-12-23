package com.efedemirc.portfolio.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TextLinesTest {

    @Test
    void returnsOneItemPerLineAndDropsBlankLines() {
        assertThat(TextLines.toList("One\r\n\r\n Two \n")).containsExactly("One", "Two");
    }
}
