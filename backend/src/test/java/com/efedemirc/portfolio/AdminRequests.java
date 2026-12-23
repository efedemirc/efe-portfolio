package com.efedemirc.portfolio;

import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Sends a request the way the admin page does: token cookie, CSRF cookie and the matching header. */
public final class AdminRequests {

    private static final String CSRF = "00000000-0000-0000-0000-000000000000";

    private AdminRequests() {
    }

    public static RequestPostProcessor asAdmin(String token) {
        return request -> {
            request.setCookies(new Cookie("admin_token", token), new Cookie("XSRF-TOKEN", CSRF));
            request.addHeader("X-XSRF-TOKEN", CSRF);
            return request;
        };
    }
}
