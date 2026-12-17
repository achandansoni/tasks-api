package com.example.tasks.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityBeans {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Checks credentials: loads the user with our UserDetailsService, then compares the password hash
    @Bean
    AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // Chain 1: only requests under /api/session/** come here. They need a logged-in session.
    // Spring tries the chains in @Order and uses the FIRST one whose securityMatcher fits.
    @Bean
    @Order(1)
    SecurityFilterChain sessionChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/session/**")
                .csrf(csrf -> csrf.disable()) // turned on in step 4e
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                // Without this, an anonymous request gets 403. We want 401 "not logged in".
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    // Chain 2: everything else (login, register, Swagger, the other controllers for now).
    // It has no securityMatcher, so it matches ANY request and must stay LAST.
    @Bean
    @Order(2)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // Temporary: open until the JWT (step 5) and Okta (step 6) chains protect the rest
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
