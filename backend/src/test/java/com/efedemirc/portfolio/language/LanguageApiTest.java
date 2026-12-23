package com.efedemirc.portfolio.language;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional // rows inserted by a test are rolled back
class LanguageApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void returnsTheSeededLanguagesInTheChosenOrder() {
        var response = mvc.get().uri("/api/languages").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).bodyJson().extractingPath("$[*].name").asArray()
                .containsExactly("Turkish", "English", "German");
        assertThat(response).bodyJson().extractingPath("$[*].level").asArray().containsExactly("Native", "C1", "A1");
    }

    @Test
    void sortsBySortOrderAndKeepsInsertionOrderForEqualValues() {
        jdbc.update("INSERT INTO language (name, level, sort_order) VALUES ('Second', 'A1', 0), ('Third', 'A1', 0), ('First', 'A1', -1)");
        jdbc.update("UPDATE language SET level = 'A2' WHERE name = 'Second'"); // moves the row in the table

        var response = mvc.get().uri("/api/languages").exchange();

        assertThat(response).bodyJson().extractingPath("$[0].name").isEqualTo("First");
        assertThat(response).bodyJson().extractingPath("$[1].name").isEqualTo("Second");
        assertThat(response).bodyJson().extractingPath("$[2].name").isEqualTo("Third");
    }

    @Test
    void isReadOnly() {
        assertThat(mvc.post().uri("/api/languages")).hasStatus(HttpStatus.METHOD_NOT_ALLOWED);
    }
}
