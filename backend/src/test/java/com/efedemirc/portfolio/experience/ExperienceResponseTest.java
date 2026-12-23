package com.efedemirc.portfolio.experience;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ExperienceResponseTest {

    @Test
    void splitsOneHighlightPerLineAndDropsBlankLines() {
        assertThat(ExperienceResponse.toHighlights("One\r\n\r\n Two \n")).containsExactly("One", "Two");
    }
}
