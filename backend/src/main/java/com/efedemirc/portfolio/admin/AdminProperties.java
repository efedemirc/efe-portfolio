package com.efedemirc.portfolio.admin;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Raw values from the environment. They are checked in {@link AdminCredentials} and not with
 * bean validation, because Spring Boot prints rejected values in the startup error.
 */
@ConfigurationProperties("admin")
public record AdminProperties(String username, String passwordHash, String jwtSecret) {

    @Override
    public String toString() {
        return "AdminProperties[values hidden]";
    }
}
