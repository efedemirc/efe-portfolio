package com.efedemirc.portfolio.education;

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
class EducationApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void returnsTheSeededDegree() {
        var response = mvc.get().uri("/api/education").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).bodyJson().extractingPath("$.length()").isEqualTo(1);
        assertThat(response).bodyJson().extractingPath("$[0].degree").isEqualTo("B.Sc. Software Engineering");
        assertThat(response).bodyJson().extractingPath("$[0].institution")
                .isEqualTo("University of Europe for Applied Sciences (UE)");
        assertThat(response).bodyJson().extractingPath("$[0].location").isEqualTo("Potsdam, Germany");
        assertThat(response).bodyJson().extractingPath("$[0].startDate").isEqualTo("2023-09-01");
        assertThat(response).bodyJson().extractingPath("$[0].endDate").isEqualTo("2026-09-30");
    }

    @Test
    void putsTheLatestStartFirstAndKeepsAnOpenEndDateNull() {
        jdbc.update("INSERT INTO education (degree, institution, start_date) VALUES ('Newer', 'X', DATE '2030-01-01')");
        jdbc.update("INSERT INTO education (degree, institution, start_date) VALUES ('Newest', 'X', DATE '2030-01-01')");
        jdbc.update("UPDATE education SET institution = 'Changed' WHERE degree = 'Newer'"); // moves the row in the table

        var response = mvc.get().uri("/api/education").exchange();

        assertThat(response).bodyJson().extractingPath("$[0].degree").isEqualTo("Newest");
        assertThat(response).bodyJson().extractingPath("$[0].endDate").isNull();
        assertThat(response).bodyJson().extractingPath("$[1].degree").isEqualTo("Newer");
    }

    @Test
    void isReadOnly() {
        assertThat(mvc.post().uri("/api/education")).hasStatus(HttpStatus.METHOD_NOT_ALLOWED);
    }
}
