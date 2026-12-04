package com.vihini.inventory.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import javax.sql.DataSource;

/** Loads users from our own app_users table instead of Spring Security's default schema. */
@Configuration
public class UserStoreConfig {

    @Bean
    UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);
        users.setUsersByUsernameQuery(
                "SELECT username, password_hash, enabled FROM app_users WHERE username = ?");
        users.setAuthoritiesByUsernameQuery(
                "SELECT username, 'ROLE_USER' FROM app_users WHERE username = ?");
        return users;
    }
}
