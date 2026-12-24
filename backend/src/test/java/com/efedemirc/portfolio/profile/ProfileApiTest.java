package com.efedemirc.portfolio.profile;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProfileApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void returnsTheProfileWithTheLatestLinks() {
        var response = mvc.get().uri("/api/profile").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).bodyJson().extractingPath("$.fullName").isEqualTo("Efe Demir Civelek");
        assertThat(response).bodyJson().extractingPath("$.linkedinUrl")
                .isEqualTo("https://www.linkedin.com/in/efe-demir-civelek-774201298/");
    }

    @Test
    void doesNotPublishAnEmailAddress() {
        assertThat(mvc.get().uri("/api/profile").exchange()).bodyJson().extractingPath("$.email").isNull();
    }
}
