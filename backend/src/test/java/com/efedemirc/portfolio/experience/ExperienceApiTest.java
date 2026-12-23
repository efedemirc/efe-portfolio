package com.efedemirc.portfolio.experience;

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
class ExperienceApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void returnsTheSeededJobsNewestFirst() {
        var response = mvc.get().uri("/api/experience").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).bodyJson().extractingPath("$[*].jobTitle").asArray()
                .containsExactly("Working Student, Full Stack Development", "AI Intern, Workflow Optimization");
        assertThat(response).bodyJson().extractingPath("$[0].companyName").isEqualTo("Solutiance AG");
        assertThat(response).bodyJson().extractingPath("$[0].location").isEqualTo("Potsdam, Germany");
        assertThat(response).bodyJson().extractingPath("$[0].startDate").isEqualTo("2026-04-01");
        assertThat(response).bodyJson().extractingPath("$[0].endDate").isEqualTo("2026-10-02");
        assertThat(response).bodyJson().extractingPath("$[0].highlights").asArray().hasSize(3);
        assertThat(response).bodyJson().extractingPath("$[1].highlights").asArray()
                .containsExactly("Workflow optimization and prompt engineering for internal processes");
    }

    @Test
    void putsALaterStartDateFirstAndKeepsAnOpenEndDateNull() {
        jdbc.update("""
                INSERT INTO experience (company, role, start_date, description)
                VALUES ('Next Company', 'Developer', DATE '2030-01-01', 'First task')
                """);

        var response = mvc.get().uri("/api/experience").exchange();

        assertThat(response).bodyJson().extractingPath("$[0].companyName").isEqualTo("Next Company");
        assertThat(response).bodyJson().extractingPath("$[0].endDate").isNull();
    }

    @Test
    void isReadOnlyForVisitors() {
        assertThat(mvc.post().uri("/api/experience")).hasStatus(HttpStatus.UNAUTHORIZED);
    }
}
