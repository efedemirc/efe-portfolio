package com.efedemirc.portfolio;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Admin login for tests. Everything is generated on each run, so no credentials live in the repository. */
public final class TestAdmin {

    public static final String USERNAME = "test-admin";
    public static final String PASSWORD = UUID.randomUUID().toString();
    public static final String PASSWORD_HASH = new BCryptPasswordEncoder(10).encode(PASSWORD);
    public static final String JWT_SECRET = randomSecret();

    private TestAdmin() {
    }

    public static String randomSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
