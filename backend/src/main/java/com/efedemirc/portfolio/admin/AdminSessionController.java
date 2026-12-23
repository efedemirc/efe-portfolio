package com.efedemirc.portfolio.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.Duration;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminSessionController {

    static final String COOKIE_NAME = "admin_token";

    private final AdminCredentials credentials;
    private final AdminTokenService tokens;
    private final LoginRateLimiter rateLimiter;

    public AdminSessionController(
            AdminCredentials credentials, AdminTokenService tokens, LoginRateLimiter rateLimiter) {
        this.credentials = credentials;
        this.tokens = tokens;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest login, HttpServletRequest request) {
        String address = request.getRemoteAddr();
        Optional<Duration> wait = rateLimiter.tryAcquire(address);
        if (wait.isPresent()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(Math.max(1, wait.get().toSeconds())))
                    .build();
        }
        if (!credentials.matches(login.username(), login.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        rateLimiter.reset(address);
        return noContentWithCookie(tokens.issue(), AdminTokenService.LIFETIME);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return noContentWithCookie("", Duration.ZERO);
    }

    /** Open to everyone: reading the CSRF token here sends its cookie, which the login needs. */
    @GetMapping("/session")
    public ResponseEntity<SessionResponse> session(Principal principal, CsrfToken csrfToken) {
        csrfToken.getToken();
        return principal == null
                ? ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
                : ResponseEntity.ok(new SessionResponse(principal.getName()));
    }

    private static ResponseEntity<Void> noContentWithCookie(String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true) // scripts cannot read it
                .secure(true) // HTTPS only; browsers make an exception for localhost
                .sameSite("Strict") // not sent with requests from other sites
                .path("/api")
                .maxAge(maxAge)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }
}
