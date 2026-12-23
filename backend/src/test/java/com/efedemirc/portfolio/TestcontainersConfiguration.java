package com.efedemirc.portfolio;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Starts a disposable PostgreSQL for integration tests. Flyway builds the schema in it,
 * so every test run also proves that the migrations work on an empty database.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        // Same major version as docker-compose.yml
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
