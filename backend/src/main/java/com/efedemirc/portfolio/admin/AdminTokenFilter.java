package com.efedemirc.portfolio.admin;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

/**
 * Logs the admin in for one request, based on the token cookie.
 *
 * <p>Spring's oauth2ResourceServer is not used on purpose: it skips the CSRF check for every request
 * that carries a token. That is right for an Authorization header, but not for a cookie, which the
 * browser also sends with requests started by other sites.
 */
class AdminTokenFilter extends OncePerRequestFilter {

    private final AdminTokenService tokens;

    AdminTokenFilter(AdminTokenService tokens) {
        this.tokens = tokens;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Cookie cookie = WebUtils.getCookie(request, AdminSessionController.COOKIE_NAME);
        if (cookie != null) {
            tokens.verify(cookie.getValue()).ifPresent(AdminTokenFilter::authenticate);
        }
        chain.doFilter(request, response);
    }

    private static void authenticate(String username) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        SecurityContextHolder.setContext(context);
    }
}
