package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.efedemirc.portfolio.TestAdmin;
import org.junit.jupiter.api.Test;

class AdminCredentialsTest {

    private static final String HASH = TestAdmin.PASSWORD_HASH;
    private static final String SECRET = TestAdmin.JWT_SECRET;

    @Test
    void acceptsValuesWithTheQuotesFromTheEnvFile() {
        var credentials = new AdminCredentials(new AdminProperties("'efe'", "'" + HASH + "'", "\"" + SECRET + "\""));

        assertThat(credentials.matches("efe", TestAdmin.PASSWORD)).isTrue();
        assertThat(credentials.matches("efe", "wrong")).isFalse();
        assertThat(credentials.matches("other", TestAdmin.PASSWORD)).isFalse();
    }

    @Test
    void namesEveryMissingVariableAtOnce() {
        assertThatExceptionOfType(InvalidAdminConfigurationException.class)
                .isThrownBy(() -> new AdminCredentials(new AdminProperties("", null, " ")))
                .withMessageContainingAll("ADMIN_USERNAME", "ADMIN_PASSWORD_HASH", "JWT_SECRET");
    }

    @Test
    void explainsAHashThatWasCutBecauseOfMissingQuotes() {
        assertThatExceptionOfType(InvalidAdminConfigurationException.class)
                .isThrownBy(() -> new AdminCredentials(new AdminProperties("efe", "$2y$12", SECRET)))
                .withMessageContainingAll("ADMIN_PASSWORD_HASH", "single quotes")
                .withMessageNotContaining("$2y$12");
    }

    @Test
    void rejectsAWeakHashCost() {
        String weak = HASH.replaceFirst("\\$10\\$", "\\$04\\$");

        assertThatExceptionOfType(InvalidAdminConfigurationException.class)
                .isThrownBy(() -> new AdminCredentials(new AdminProperties("efe", weak, SECRET)))
                .withMessageContaining("ADMIN_PASSWORD_HASH");
    }

    @Test
    void rejectsAShortOrUnreadableSecretWithoutPrintingIt() {
        for (String secret : new String[] {"c2hvcnQ=", "not base64 at all!"}) {
            assertThatExceptionOfType(InvalidAdminConfigurationException.class)
                    .isThrownBy(() -> new AdminCredentials(new AdminProperties("efe", HASH, secret)))
                    .withMessageContaining("JWT_SECRET")
                    .withMessageNotContaining(secret);
        }
    }

    @Test
    void rejectsAUsernameThatTheEnvFileCannotStoreReliably() {
        assertThatExceptionOfType(InvalidAdminConfigurationException.class)
                .isThrownBy(() -> new AdminCredentials(new AdminProperties("\u015fef", HASH, SECRET)))
                .withMessageContaining("ADMIN_USERNAME");
    }

    @Test
    void neverPrintsTheValues() {
        assertThat(new AdminProperties("efe", HASH, SECRET).toString()).doesNotContain(HASH, SECRET);
    }
}
