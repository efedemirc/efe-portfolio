package com.efedemirc.portfolio.skill;

import static com.efedemirc.portfolio.AdminRequests.asAdmin;
import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import com.efedemirc.portfolio.admin.AdminTokenService;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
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
class SkillAdminApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private AdminTokenService tokens;

    private static final String VALID = """
            {"name": "New item", "skills": ["One", "Two"]}
            """;

    @Test
    void addsNewItemsAtTheEndAndUpdatesAndDeletesThem() {
        int before = ids().size();
        assertThat(send(HttpMethod.POST, "skills", VALID)).hasStatus(HttpStatus.CREATED);
        assertThat(ids()).hasSize(before + 1);
        Integer id = ids().getLast();
        String item = "$[" + before + "]";
        assertThat(mvc.get().uri("/api/skills")).bodyJson().extractingPath(item + ".name").isEqualTo("New item");
        assertThat(mvc.get().uri("/api/skills")).bodyJson().extractingPath(item + ".skills").asArray()
                .containsExactly("One", "Two");

        assertThat(send(HttpMethod.PUT, "skills/" + id, VALID.replace("New item", "Changed"))).hasStatusOk();
        assertThat(mvc.get().uri("/api/skills")).bodyJson().extractingPath(item + ".name").isEqualTo("Changed");

        assertThat(send(HttpMethod.DELETE, "skills/" + id, "")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(ids()).hasSize(before).doesNotContain(id);
    }

    @Test
    void savesTheChosenOrder() {
        List<Integer> reversed = ids().reversed();

        assertThat(send(HttpMethod.PUT, "skills/order", order(reversed))).hasStatus(HttpStatus.NO_CONTENT);

        assertThat(ids()).isEqualTo(reversed);
    }

    @Test
    void refusesAnOrderThatDoesNotMatchTheCurrentItems() {
        List<Integer> current = ids();
        List<Integer> duplicate = new ArrayList<>(current);
        duplicate.set(0, current.getLast());
        List<Integer> unknown = new ArrayList<>(current);
        unknown.set(0, 999999);

        for (var wrong : List.of(duplicate, unknown, current.subList(1, current.size()))) {
            assertThat(send(HttpMethod.PUT, "skills/order", order(wrong))).hasStatus(HttpStatus.CONFLICT);
        }
        assertThat(send(HttpMethod.PUT, "skills/order", "{\"ids\": [null]}")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(ids()).isEqualTo(current);
    }

    @Test
    void anUnknownItemIsNotFound() {
        assertThat(send(HttpMethod.PUT, "skills/999999", VALID)).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(send(HttpMethod.DELETE, "skills/999999", "")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "New item | '' | name | must not be blank",
            "[\"One\", \"Two\"] | [] | skills | size must be between 1 and 30"})
    void explainsInvalidValues(String valid, String invalid, String field, String message) {
        var response = send(HttpMethod.POST, "skills", VALID.replace(valid, invalid));

        assertThat(response).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(response).bodyJson().extractingPath("$.errors." + field).isEqualTo(message);
    }

    private List<Integer> ids() {
        byte[] body = mvc.get().uri("/api/skills").exchange().getResponse().getContentAsByteArray();
        return JsonPath.read(new String(body, StandardCharsets.UTF_8), "$[*].id");
    }

    private static String order(List<Integer> ids) {
        return "{\"ids\": " + ids + "}";
    }

    private MvcTestResult send(HttpMethod method, String path, String body) {
        return mvc.method(method).uri("/api/admin/" + path).with(asAdmin(tokens.issue()))
                .header("Accept-Language", "tr-TR")
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }
}
