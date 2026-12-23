package com.efedemirc.portfolio.skill;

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
class SkillApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void returnsTheSeededCategoriesInTheChosenOrder() {
        var response = mvc.get().uri("/api/skills").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).bodyJson().extractingPath("$[*].name").asArray().containsExactly(
                "Programming Languages", "Backend", "Frontend", "Databases", "Machine Learning", "Tools and Testing");
        assertThat(response).bodyJson().extractingPath("$[0].skills").asArray()
                .containsExactly("Java", "TypeScript", "JavaScript", "Python", "SQL");
        assertThat(response).bodyJson().extractingPath("$[3].skills").asArray().containsExactly("PostgreSQL");
    }

    @Test
    void sortsBySortOrderAndKeepsInsertionOrderForEqualValues() {
        insert("Second", 0);
        insert("Third", 0);
        insert("First", -1);
        // An update moves the row behind "Third" in the table, so only the id can restore the order.
        jdbc.update("UPDATE skill_category SET skills = 'Changed' WHERE name = 'Second'");

        var response = mvc.get().uri("/api/skills").exchange();

        assertThat(response).bodyJson().extractingPath("$[0].name").isEqualTo("First");
        assertThat(response).bodyJson().extractingPath("$[1].name").isEqualTo("Second");
        assertThat(response).bodyJson().extractingPath("$[2].name").isEqualTo("Third");
    }

    @Test
    void isReadOnly() {
        assertThat(mvc.post().uri("/api/skills")).hasStatus(HttpStatus.METHOD_NOT_ALLOWED);
    }

    private void insert(String name, int sortOrder) {
        jdbc.update("INSERT INTO skill_category (name, skills, sort_order) VALUES (?, 'Java', ?)", name, sortOrder);
    }
}
