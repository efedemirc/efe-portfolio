package com.efedemirc.portfolio.project;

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
class ProjectApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void returnsTheSeededProjectsInTheChosenOrder() {
        var response = mvc.get().uri("/api/projects").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).bodyJson().extractingPath("$[*].title").asArray().containsExactly(
                "Dysarthria Detection from Speech",
                "Fake News Detection: What Is the Model Really Learning?",
                "Portfolio Website");
        assertThat(response).bodyJson().extractingPath("$[0].description").asString()
                .startsWith("Machine learning pipeline that screens short voice recordings");
        assertThat(response).bodyJson().extractingPath("$[0].technologies").asArray()
                .containsExactly("Python", "scikit-learn", "librosa", "SHAP");
        assertThat(response).bodyJson().extractingPath("$[*].githubUrl").asArray().containsExactly(
                "https://github.com/efedemirc/dysarthria-detection",
                "https://github.com/efedemirc/Machine_Learning_Fake_News_Detector",
                "https://github.com/efedemirc/efe-portfolio");
        assertThat(response).bodyJson().extractingPath("$[*].year").asArray().containsExactly(2026, 2025, 2026);
    }

    @Test
    void sortsBySortOrderAndKeepsInsertionOrderForEqualValues() {
        insert("Second", 0);
        insert("Third", 0);
        insert("First", -1);
        // An update moves the row behind "Third" in the table, so only the id can restore the order.
        jdbc.update("UPDATE project SET description = 'Changed' WHERE title = 'Second'");

        var response = mvc.get().uri("/api/projects").exchange();

        assertThat(response).bodyJson().extractingPath("$[0].title").isEqualTo("First");
        assertThat(response).bodyJson().extractingPath("$[1].title").isEqualTo("Second");
        assertThat(response).bodyJson().extractingPath("$[2].title").isEqualTo("Third");
        assertThat(response).bodyJson().extractingPath("$[0].githubUrl").isNull();
    }

    @Test
    void theTextsAlsoMakeSenseInTheCv() {
        assertThat(mvc.get().uri("/api/projects")).bodyJson().extractingPath("$[2].description").asString()
                .startsWith("My personal portfolio website. Content is stored in PostgreSQL")
                .endsWith("real database.");
    }

    @Test
    void isReadOnly() {
        assertThat(mvc.post().uri("/api/projects")).hasStatus(HttpStatus.METHOD_NOT_ALLOWED);
    }

    private void insert(String title, int sortOrder) {
        jdbc.update("""
                INSERT INTO project (title, description, technologies, year, sort_order)
                VALUES (?, 'Description', 'Java', 2026, ?)
                """, title, sortOrder);
    }
}
