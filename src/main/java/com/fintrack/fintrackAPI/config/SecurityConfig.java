package com.fintrack.fintrackAPI.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for development mode.
 * Disables authentication/authorization for local testing.
 * In production, implement proper JWT-based authentication.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for development (API-only, no forms)
            .csrf(csrf -> csrf.disable())
            // Allow all requests without authentication for development
            .authorizeHttpRequests(authz -> authz
                .anyRequest().permitAll()
            )
            // Disable HTTP Basic authentication prompts
            .httpBasic(basic -> basic.disable());
        
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // Empty UserDetailsService to suppress default password generation
        return new InMemoryUserDetailsManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
