package com.example.tasks.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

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
    SecurityFilterChain sessionChain(HttpSecurity http, JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .securityMatcher("/api/session/**")
                // Sessions use a cookie that browsers send automatically, so this chain needs CSRF protection.
                // spa() keeps the token in a readable XSRF-TOKEN cookie; the client sends it back in X-XSRF-TOKEN.
                .csrf(csrf -> csrf.spa())
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        // Not logged in: 401 with a JSON body (the default would be 403)
                        .authenticationEntryPoint(entryPoint)
                        // Logged in but denied, e.g. a missing CSRF token: 403 with a JSON body
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // Chain 2: only requests under /api/jwt/** come here. They need a valid Bearer token.
    @Bean
    @Order(2)
    SecurityFilterChain jwtChain(HttpSecurity http, JwtDecoder jwtDecoder, JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .securityMatcher("/api/jwt/**")
                // No cookie is used for login, so there is nothing for another site to forge: CSRF is not needed
                .csrf(csrf -> csrf.disable())
                // Nothing is stored on the server between requests: no session, no JSESSIONID
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                // Reads "Authorization: Bearer <token>" and verifies it with our decoder
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.decoder(jwtDecoder))
                        // Missing, invalid or expired token: 401 with a JSON body
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // Chain 3: everything else (login, register, Swagger, the other controllers for now).
    // It has no securityMatcher, so it matches ANY request and must stay LAST.
    @Bean
    @Order(3)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // Temporary: open until the JWT (step 5) and Okta (step 6) chains protect the rest
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
