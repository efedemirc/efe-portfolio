package com.efedemirc.portfolio.profile;

import static com.efedemirc.portfolio.AdminRequests.asAdmin;
import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import com.efedemirc.portfolio.admin.AdminTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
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
@ExtendWith(OutputCaptureExtension.class)
class ProfileAdminApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private AdminTokenService tokens;

    private static final String VALID = """
            {"fullName": " Efe Şığöçü ", "headline": "Developer", "summary": "Text", "location": " ",
             "email": "someone@example.com", "githubUrl": "https://github.com/efedemirc", "linkedinUrl": null}
            """;

    @Test
    void savesTheProfileAndShowsItPublicly() {
        assertThat(send(HttpMethod.PUT, "profile", VALID)).hasStatusOk();

        var profile = mvc.get().uri("/api/profile").exchange();
        assertThat(profile).bodyJson().extractingPath("$.fullName").isEqualTo("Efe Şığöçü");
        assertThat(profile).bodyJson().extractingPath("$.location").isNull();
        assertThat(profile).bodyJson().extractingPath("$.linkedinUrl").isNull();
    }

    @ParameterizedTest
    @CsvSource({
            "' Efe Şığöçü ', ' ', fullName, must not be blank",
            "Developer, '', headline, must not be blank",
            "someone@example.com, not-an-address, email, must be a well-formed email address",
            "https://github.com/efedemirc, javascript:alert(1), githubUrl, must be an https link to github.com",
            "https://github.com/efedemirc, https://example.com, githubUrl, must be an https link to github.com"})
    void explainsWhichFieldIsWrongInEnglish(String valid, String invalid, String field, String message) {
        var response = send(HttpMethod.PUT, "profile", VALID.replace(valid, invalid));

        assertThat(response).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.errors." + field).isEqualTo(message);
    }

    @Test
    void neverRepeatsOrLogsARejectedValue(CapturedOutput output) throws Exception {
        String secret = "x".repeat(121);

        var response = send(HttpMethod.PUT, "profile", VALID.replace(" Efe Şığöçü ", secret));

        assertThat(response).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(response).bodyJson().extractingPath("$.errors.fullName").isEqualTo("size must be between 0 and 120");
        assertThat(response.getResponse().getContentAsString()).doesNotContain(secret);
        assertThat(output).doesNotContain(secret);
    }

    private MvcTestResult send(HttpMethod method, String path, String body) {
        return mvc.method(method).uri("/api/admin/" + path).with(asAdmin(tokens.issue()))
                .header("Accept-Language", "tr-TR")
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }
}
