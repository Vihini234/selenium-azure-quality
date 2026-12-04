package com.vihini.inventory.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates (or updates) the test account at startup when TEST_USER and TEST_USER_PASSWORD
 * are set. "Updates" matters: when the secret is rotated in Key Vault, the next restart
 * applies the new password. Production simply does not set these variables.
 */
@Component
class TestUserSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TestUserSeeder.class);

    private final JdbcClient jdbc;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    TestUserSeeder(JdbcClient jdbc, PasswordEncoder encoder,
                   @Value("${app.test-user.username}") String username,
                   @Value("${app.test-user.password}") String password) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username.isBlank() || password.isBlank()) {
            log.info("Test user not configured: skipping seeding");
            return;
        }
        String hash = encoder.encode(password);
        int updated = jdbc.sql("UPDATE app_users SET password_hash = :hash WHERE username = :username")
                .param("hash", hash).param("username", username)
                .update();
        if (updated == 0) {
            jdbc.sql("INSERT INTO app_users (username, password_hash) VALUES (:username, :hash)")
                    .param("username", username).param("hash", hash)
                    .update();
        }
        log.info("Test user '{}' is ready", username); // never log the password
    }
}
