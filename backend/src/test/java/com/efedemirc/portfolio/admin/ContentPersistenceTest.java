package com.efedemirc.portfolio.admin;

import static com.efedemirc.portfolio.AdminRequests.asAdmin;
import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Not transactional on purpose: inside a test transaction a change is visible even if it is never saved.
 * Every test puts the content back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ContentPersistenceTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private AdminTokenService tokens;

    @Test
    void profileChangesAreSaved() {
        String original = get("profile");
        String changed = """
                {"fullName":"A","headline":"B","summary":"C","location":"D","email":"e@example.com",\
                "githubUrl":"https://github.com/f","linkedinUrl":"https://www.linkedin.com/in/g"}""";
        try {
            send(HttpMethod.PUT, "profile", changed);
            assertThat(get("profile")).isEqualTo(changed);
        } finally {
            send(HttpMethod.PUT, "profile", original);
        }
        assertThat(get("profile")).isEqualTo(original);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "experience | {\"companyName\":\"A\",\"jobTitle\":\"B\",\"location\":\"C\",\"startDate\":\"2030-01-01\",\"endDate\":\"2030-02-01\",\"highlights\":[\"D\"]}",
            "projects | {\"title\":\"A\",\"description\":\"B\",\"technologies\":[\"C\"],\"githubUrl\":\"https://github.com/d\"}",
            "skills | {\"name\":\"A\",\"skills\":[\"B\"]}"})
    void newAndChangedItemsAreSaved(String path, String item) {
        String original = get(path);
        String changed = item.replace("\"A\"", "\"Changed\"");
        Integer id = JsonPath.read(send(HttpMethod.POST, path, item), "$.id");
        try {
            assertThat(get(path)).contains("{\"id\":" + id + "," + item.substring(1));
            send(HttpMethod.PUT, path + "/" + id, changed);
            assertThat(get(path)).contains("{\"id\":" + id + "," + changed.substring(1));
        } finally {
            send(HttpMethod.DELETE, path + "/" + id, "");
        }
        assertThat(get(path)).isEqualTo(original);
    }

    @ParameterizedTest
    @ValueSource(strings = {"projects", "skills"})
    void theOrderIsSaved(String path) {
        List<Integer> original = JsonPath.read(get(path), "$[*].id");
        try {
            send(HttpMethod.PUT, path + "/order", "{\"ids\":" + original.reversed() + "}");
            assertThat(JsonPath.<List<Integer>>read(get(path), "$[*].id")).isEqualTo(original.reversed());
        } finally {
            send(HttpMethod.PUT, path + "/order", "{\"ids\":" + original + "}");
        }
    }

    private String get(String path) {
        return new String(mvc.get().uri("/api/" + path).exchange().getResponse().getContentAsByteArray(),
                StandardCharsets.UTF_8);
    }

    private String send(HttpMethod method, String path, String body) {
        var result = mvc.method(method).uri("/api/admin/" + path).with(asAdmin(tokens.issue()))
                .contentType(MediaType.APPLICATION_JSON).content(body.getBytes(StandardCharsets.UTF_8)).exchange();
        assertThat(result).hasStatus2xxSuccessful();
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }
}
