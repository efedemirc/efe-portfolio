package com.efedemirc.portfolio.admin;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** The one admin account and the signing key. Creating it fails, and stops the startup, if a value is unusable. */
@Component
public class AdminCredentials {

    // BCrypt with a cost from 10 to 31
    private static final Pattern BCRYPT = Pattern.compile("\\$2[aby]\\$([12]\\d|3[01])\\$[./A-Za-z0-9]{53}");
    private static final Pattern PRINTABLE_ASCII = Pattern.compile("[ -~]+");
    private static final int MIN_SECRET_BYTES = 32; // HS256 needs at least 256 bits

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String username;
    private final String passwordHash;
    private final SecretKey signingKey;

    public AdminCredentials(AdminProperties properties) {
        this.username = clean(properties.username());
        this.passwordHash = clean(properties.passwordHash());
        byte[] secret = decode(clean(properties.jwtSecret()));

        List<String> problems = new ArrayList<>();
        if (username.isEmpty()) {
            problems.add("- ADMIN_USERNAME is missing.");
        } else if (!PRINTABLE_ASCII.matcher(username).matches()) {
            problems.add("- ADMIN_USERNAME may only contain unaccented letters, digits and common symbols.");
        }
        if (passwordHash.isEmpty()) {
            problems.add("- ADMIN_PASSWORD_HASH is missing.");
        } else if (!BCRYPT.matcher(passwordHash).matches()) {
            problems.add("- ADMIN_PASSWORD_HASH is not a complete BCrypt hash with a cost of at least 10. "
                    + "In the .env file it must be inside single quotes, otherwise Docker Compose cuts it at the $ signs.");
        }
        if (secret.length < MIN_SECRET_BYTES) {
            problems.add("- JWT_SECRET is missing or is not Base64 text for at least 32 random bytes.");
        }
        if (!problems.isEmpty()) {
            throw new InvalidAdminConfigurationException(problems);
        }
        this.signingKey = new SecretKeySpec(secret, "HmacSHA256");
    }

    /** Always runs BCrypt, so the response time does not reveal whether the username exists. */
    public boolean matches(String username, String password) {
        boolean passwordMatches = encoder.matches(password, passwordHash);
        return isAdmin(username) && passwordMatches;
    }

    boolean isAdmin(String username) {
        return MessageDigest.isEqual(
                this.username.getBytes(StandardCharsets.UTF_8), username.getBytes(StandardCharsets.UTF_8));
    }

    String username() {
        return username;
    }

    SecretKey signingKey() {
        return signingKey;
    }

    /** Docker Compose removes the quotes around a value in .env, Spring keeps them. */
    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.strip();
        boolean quoted = trimmed.length() >= 2
                && (trimmed.startsWith("'") && trimmed.endsWith("'")
                || trimmed.startsWith("\"") && trimmed.endsWith("\""));
        return quoted ? trimmed.substring(1, trimmed.length() - 1) : trimmed;
    }

    private static byte[] decode(String base64) {
        try {
            return Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException notBase64) {
            return new byte[0];
        }
    }
}
