package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestAdmin;
import com.efedemirc.portfolio.TestcontainersConfiguration;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
class AdminSessionApiTest {

    private static final AtomicInteger NEXT_ADDRESS = new AtomicInteger(1);

    @Autowired
    private MockMvcTester mvc;

    private String address;
    private Cookie csrf;

    @BeforeEach
    void startAsANewClient() {
        address = "198.51.100." + NEXT_ADDRESS.getAndIncrement(); // own rate limit for every test
        csrf = mvc.get().uri("/api/admin/session").exchange().getResponse().getCookie("XSRF-TOKEN");
    }

    @Test
    void theSessionRequestGivesAnonymousClientsACsrfToken() {
        assertThat(mvc.get().uri("/api/admin/session")).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(csrf).isNotNull();
    }

    @Test
    void loginSetsAProtectedCookieThatOpensTheSession() {
        var login = login(TestAdmin.USERNAME, TestAdmin.PASSWORD);

        assertThat(login).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(login.getResponse().getHeaders(HttpHeaders.SET_COOKIE))
                .filteredOn(header -> header.startsWith("admin_token="))
                .singleElement().asString()
                .contains("HttpOnly", "Secure", "SameSite=Strict", "Path=/api", "Max-Age=7200");

        var session = session(login.getResponse().getCookie("admin_token"));
        assertThat(session).hasStatusOk();
        assertThat(session).bodyJson().extractingPath("$.username").isEqualTo(TestAdmin.USERNAME);
    }

    @Test
    void aWrongUsernameLooksExactlyLikeAWrongPassword() throws Exception {
        var wrongPassword = login(TestAdmin.USERNAME, "wrong");
        var wrongUsername = login("someone-else", TestAdmin.PASSWORD);

        assertThat(wrongPassword).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(wrongUsername).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(wrongUsername.getResponse().getContentAsString())
                .isEqualTo(wrongPassword.getResponse().getContentAsString());
        assertThat(wrongUsername.getResponse().getCookie("admin_token")).isNull();
        assertThat(wrongPassword.getResponse().getCookie("admin_token")).isNull();
    }

    @Test
    void incompleteLoginsAreRejected() {
        assertThat(login("", "")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void anOverlongPasswordIsRefusedWithoutBeingLogged(CapturedOutput output) {
        String password = UUID.randomUUID().toString().repeat(3);

        assertThat(login(TestAdmin.USERNAME, password)).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(output).doesNotContain(password);
    }

    @Test
    void loginNeedsTheCsrfToken() {
        assertThat(mvc.post().uri("/api/admin/login").contentType(MediaType.APPLICATION_JSON)
                .content(json(TestAdmin.USERNAME, TestAdmin.PASSWORD))).hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void aValidAdminCookieDoesNotReplaceTheCsrfToken() {
        Cookie token = login(TestAdmin.USERNAME, TestAdmin.PASSWORD).getResponse().getCookie("admin_token");

        assertThat(mvc.post().uri("/api/admin/logout").cookie(token)).hasStatus(HttpStatus.FORBIDDEN);
        assertThat(mvc.post().uri("/api/admin/logout").cookie(token, csrf)).hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void logoutDeletesTheCookie() {
        Cookie token = login(TestAdmin.USERNAME, TestAdmin.PASSWORD).getResponse().getCookie("admin_token");

        var logout = mvc.post().uri("/api/admin/logout").cookie(token, csrf)
                .header("X-XSRF-TOKEN", csrf.getValue()).exchange();

        assertThat(logout).hasStatus(HttpStatus.NO_CONTENT);
        Cookie deleted = logout.getResponse().getCookie("admin_token");
        assertThat(deleted.getMaxAge()).isZero();
        assertThat(deleted.getPath()).isEqualTo("/api");
    }

    @Test
    void acceptsOnlyTokensItSignedItself() throws Exception {
        Instant now = Instant.now();
        JWTClaimsSet valid = claims(TestAdmin.USERNAME, "efe-portfolio", now.plus(1, ChronoUnit.HOURS));

        // Guard: this hand-made token is accepted, so the rejections below have the right reason.
        assertThat(session(signed(valid, TestAdmin.JWT_SECRET))).hasStatusOk();

        assertRejected(signed(valid, TestAdmin.randomSecret()));
        assertRejected(new Cookie("admin_token", new PlainJWT(valid).serialize()));
        assertRejected(signed(claims(TestAdmin.USERNAME, "efe-portfolio", now.minus(5, ChronoUnit.MINUTES)),
                TestAdmin.JWT_SECRET));
        assertRejected(signed(claims(TestAdmin.USERNAME, "another-app", now.plus(1, ChronoUnit.HOURS)),
                TestAdmin.JWT_SECRET));
        assertRejected(signed(claims("former-admin", "efe-portfolio", now.plus(1, ChronoUnit.HOURS)),
                TestAdmin.JWT_SECRET));
        assertRejected(new Cookie("admin_token", "not-a-token"));
    }

    @Test
    void theTokenIsNotAcceptedInTheAuthorizationHeader() {
        Cookie token = login(TestAdmin.USERNAME, TestAdmin.PASSWORD).getResponse().getCookie("admin_token");

        assertThat(mvc.get().uri("/api/admin/session").header("Authorization", "Bearer " + token.getValue()))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void blocksAnAddressAfterFiveFailedLogins() {
        for (int i = 0; i < 5; i++) {
            assertThat(login(TestAdmin.USERNAME, "wrong")).hasStatus(HttpStatus.UNAUTHORIZED);
        }

        var blocked = login(TestAdmin.USERNAME, TestAdmin.PASSWORD);
        assertThat(blocked).hasStatus(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(Integer.parseInt(blocked.getResponse().getHeader("Retry-After"))).isBetween(1, 900);

        address = "203.0.113.1";
        assertThat(login(TestAdmin.USERNAME, TestAdmin.PASSWORD)).hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void aSuccessfulLoginClearsTheFailedAttempts() {
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 4; i++) {
                assertThat(login(TestAdmin.USERNAME, "wrong")).hasStatus(HttpStatus.UNAUTHORIZED);
            }
            assertThat(login(TestAdmin.USERNAME, TestAdmin.PASSWORD)).hasStatus(HttpStatus.NO_CONTENT);
        }
    }

    private MvcTestResult login(String username, String password) {
        return mvc.post().uri("/api/admin/login")
                .with(request -> {
                    request.setRemoteAddr(address);
                    return request;
                })
                .cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue())
                .contentType(MediaType.APPLICATION_JSON).content(json(username, password))
                .exchange();
    }

    private MvcTestResult session(Cookie token) {
        return mvc.get().uri("/api/admin/session").cookie(token).exchange();
    }

    private void assertRejected(Cookie token) {
        assertThat(session(token)).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    private static String json(String username, String password) {
        return "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password);
    }

    private static JWTClaimsSet claims(String subject, String issuer, Instant expiresAt) {
        return new JWTClaimsSet.Builder().subject(subject).issuer(issuer)
                .issueTime(Date.from(expiresAt.minus(2, ChronoUnit.HOURS)))
                .expirationTime(Date.from(expiresAt)).build();
    }

    private static Cookie signed(JWTClaimsSet claims, String secret) throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(Base64.getDecoder().decode(secret)));
        return new Cookie("admin_token", jwt.serialize());
    }
}
