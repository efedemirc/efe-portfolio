package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PublicAccessTest {

    @Autowired
    private MockMvcTester mvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/profile", "/api/experience", "/api/projects", "/api/skills", "/actuator/health"})
    void visitorsCanReadContentWithoutReceivingACookie(String path) {
        var response = mvc.get().uri(path).exchange();

        assertThat(response).hasStatusOk();
        assertThat(response.getResponse().getHeader(HttpHeaders.SET_COOKIE)).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/profile", "/actuator/health"})
    void aBrokenAdminCookieDoesNotBlockPublicContent(String path) {
        assertThat(mvc.get().uri(path).cookie(new Cookie("admin_token", "broken"))).hasStatusOk();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/profile", "/actuator/health"})
    void uptimeMonitorsCanUseHead(String path) {
        assertThat(mvc.head().uri(path)).hasStatusOk();
    }

    @ParameterizedTest
    @CsvSource({
            "PUT, /api/profile",
            "POST, /api/experience",
            "PUT, /api/experience/1",
            "DELETE, /api/projects/1",
            "PATCH, /api/skills",
            "GET, /api/experience/1",
            "GET, /api/unknown",
            "GET, /actuator",
            "GET, /actuator/env",
            "GET, /error",
            "GET, /",
            "GET, /login",
            "GET, /api/admin/anything"})
    void everythingElseIsClosed(String method, String path) {
        assertThat(mvc.method(HttpMethod.valueOf(method)).uri(path)).hasStatus(HttpStatus.UNAUTHORIZED);
    }
}
