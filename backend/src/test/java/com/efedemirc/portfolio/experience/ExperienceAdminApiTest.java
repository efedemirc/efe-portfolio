package com.efedemirc.portfolio.experience;

import static com.efedemirc.portfolio.AdminRequests.asAdmin;
import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import com.efedemirc.portfolio.admin.AdminTokenService;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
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
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ExperienceAdminApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private AdminTokenService tokens;

    private static final String VALID = """
            {"companyName": "Örnek Yazılım", "jobTitle": "Engineer", "location": "", "startDate": "2030-01-01",
             "endDate": null, "highlights": [" First ", "Second"]}
            """;

    @Test
    void createsUpdatesAndDeletesAJob() {
        var created = send(HttpMethod.POST, "experience", VALID);
        assertThat(created).hasStatus(HttpStatus.CREATED);
        Integer id = JsonPath.read(body(created), "$.id");

        var list = mvc.get().uri("/api/experience").exchange();
        assertThat(list).bodyJson().extractingPath("$[0].companyName").isEqualTo("Örnek Yazılım");
        assertThat(list).bodyJson().extractingPath("$[0].location").isNull();
        assertThat(list).bodyJson().extractingPath("$[0].highlights").asArray().containsExactly("First", "Second");

        assertThat(send(HttpMethod.PUT, "experience/" + id, VALID.replace("Engineer", "Lead"))).hasStatusOk();
        assertThat(mvc.get().uri("/api/experience")).bodyJson().extractingPath("$[0].jobTitle").isEqualTo("Lead");

        assertThat(send(HttpMethod.DELETE, "experience/" + id, "")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mvc.get().uri("/api/experience")).bodyJson().extractingPath("$[*].id").asArray()
                .isNotEmpty().doesNotContain(id);
    }

    @Test
    void anUnknownJobIsNotFound() {
        assertThat(send(HttpMethod.PUT, "experience/999999", VALID)).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(send(HttpMethod.DELETE, "experience/999999", "")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "\"endDate\": null | \"endDate\": \"2029-12-31\" | endDate | must not be before the start date",
            "\"2030-01-01\" | null | startDate | must not be null",
            "[\" First \", \"Second\"] | [] | highlights | size must be between 1 and 30",
            "[\" First \", \"Second\"] | null | highlights | must not be null",
            "\" First \" | \"  \" | highlights[0] | must be a single line of text",
            "\" First \" | null | highlights[0] | must be a single line of text",
            "\"Second\" | \"a\\nb\" | highlights[1] | must be a single line of text"})
    void explainsInvalidValues(String valid, String invalid, String field, String message) {
        var response = send(HttpMethod.POST, "experience", VALID.replace(valid, invalid));

        assertThat(response).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(response).bodyJson().extractingPath("$.errors['" + field + "']").isEqualTo(message);
    }

    @Test
    void aJobMayStartAndEndOnTheSameDay() {
        assertThat(send(HttpMethod.POST, "experience", VALID.replace("\"endDate\": null", "\"endDate\": \"2030-01-01\"")))
                .hasStatus(HttpStatus.CREATED);
    }

    private static String body(MvcTestResult result) {
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    private MvcTestResult send(HttpMethod method, String path, String body) {
        return mvc.method(method).uri("/api/admin/" + path).with(asAdmin(tokens.issue()))
                .header("Accept-Language", "tr-TR")
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }
}
