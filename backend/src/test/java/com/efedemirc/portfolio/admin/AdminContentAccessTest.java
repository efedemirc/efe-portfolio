package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class AdminContentAccessTest {

    private static final String BODY = """
            {"fullName": "X", "headline": "X", "summary": "X",
             "companyName": "X", "jobTitle": "X", "startDate": "2020-01-01", "highlights": ["X"],
             "title": "X", "description": "X", "technologies": ["X"],
             "name": "X", "skills": ["X"], "ids": [3, 2, 1]}
            """;

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private AdminTokenService tokens;

    @ParameterizedTest
    @CsvSource({
            "PUT, /api/admin/profile",
            "POST, /api/admin/experience",
            "PUT, /api/admin/experience/1",
            "DELETE, /api/admin/experience/1",
            "POST, /api/admin/projects",
            "PUT, /api/admin/projects/1",
            "DELETE, /api/admin/projects/1",
            "PUT, /api/admin/projects/order",
            "POST, /api/admin/skills",
            "PUT, /api/admin/skills/1",
            "DELETE, /api/admin/skills/1",
            "PUT, /api/admin/skills/order"})
    void changesNeedALoginAndACsrfToken(String method, String path) throws Exception {
        String before = publicContent();
        var csrf = new Cookie("XSRF-TOKEN", "00000000-0000-0000-0000-000000000000");
        var login = new Cookie("admin_token", tokens.issue());

        assertThat(mvc.method(HttpMethod.valueOf(method)).uri(path).cookie(csrf)
                .header("X-XSRF-TOKEN", csrf.getValue())
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(mvc.method(HttpMethod.valueOf(method)).uri(path).cookie(login, csrf)
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).hasStatus(HttpStatus.FORBIDDEN);

        assertThat(publicContent()).isEqualTo(before);
    }

    private String publicContent() throws Exception {
        var content = new StringBuilder();
        for (String path : List.of("/api/profile", "/api/experience", "/api/projects", "/api/skills")) {
            content.append(mvc.get().uri(path).exchange().getResponse().getContentAsString());
        }
        return content.toString();
    }
}
