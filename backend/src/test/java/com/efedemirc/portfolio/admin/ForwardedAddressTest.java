package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestAdmin;
import com.efedemirc.portfolio.TestcontainersConfiguration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/** Uses a real server, because Tomcat and not Spring MVC decides which client address counts. */
class ForwardedAddressTest {

    @Nested
    @SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
    @Import(TestcontainersConfiguration.class)
    class WithoutAProxy {

        @LocalServerPort
        private int port;

        @Test
        void aForgedHeaderDoesNotResetTheLimit() throws Exception {
            for (int i = 1; i <= 5; i++) {
                assertThat(failedLogin(port, "198.51.100." + i)).isEqualTo(401);
            }
            assertThat(failedLogin(port, "198.51.100.6")).isEqualTo(429);
        }
    }

    @Nested
    @SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "server.forward-headers-strategy=native")
    @Import(TestcontainersConfiguration.class)
    class BehindATrustedProxy {

        @LocalServerPort
        private int port;

        @Test
        void countsTheVisitorAndNotTheProxy() throws Exception {
            for (int i = 1; i <= 5; i++) {
                assertThat(failedLogin(port, "198.51.100.1")).isEqualTo(401);
            }
            assertThat(failedLogin(port, "198.51.100.1")).isEqualTo(429);
            assertThat(failedLogin(port, "198.51.100.2")).isEqualTo(401);
        }
    }

    private static int failedLogin(int port, String forwardedFor) throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            URI base = URI.create("http://localhost:" + port);
            HttpResponse<Void> session = client.send(
                    HttpRequest.newBuilder(base.resolve("/api/admin/session")).build(),
                    HttpResponse.BodyHandlers.discarding());
            String csrf = session.headers().firstValue("Set-Cookie").orElseThrow()
                    .replaceFirst("^XSRF-TOKEN=([^;]+).*$", "$1");
            HttpRequest login = HttpRequest.newBuilder(base.resolve("/api/admin/login"))
                    .header("Cookie", "XSRF-TOKEN=" + csrf)
                    .header("X-XSRF-TOKEN", csrf)
                    .header("X-Forwarded-For", forwardedFor)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            "{\"username\":\"" + TestAdmin.USERNAME + "\",\"password\":\"wrong\"}"))
                    .build();
            return client.send(login, HttpResponse.BodyHandlers.discarding()).statusCode();
        }
    }
}
