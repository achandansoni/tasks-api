package com.example.tasks.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityBeans {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Checks credentials: loads the user with our UserDetailsService, then compares
    // the password hash
    @Bean
    AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // Chain 1: only requests under /api/session/** come here. They need a logged-in
    // session.
    // Spring tries the chains in @Order and uses the FIRST one whose
    // securityMatcher fits.
    @Bean
    @Order(1)
    SecurityFilterChain sessionChain(HttpSecurity http, JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .securityMatcher("/api/session/**")
                // TEMPORARY: CSRF is off so REST files can POST/PUT/DELETE without an
                // X-XSRF-TOKEN header.
                // Turn it back on (csrf.spa()) before using this chain from a browser.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        // Not logged in: 401 with a JSON body (the default would be 403)
                        .authenticationEntryPoint(entryPoint)
                        // Logged in but denied, e.g. a missing CSRF token: 403 with a JSON body
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // Chain 2: only requests under /api/jwt/** come here. They need a valid Bearer
    // token.
    @Bean
    @Order(2)
    SecurityFilterChain jwtChain(HttpSecurity http, JwtDecoder jwtDecoder, JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .securityMatcher("/api/jwt/**")
                // No cookie is used for login, so there is nothing for another site to forge:
                // CSRF is not needed
                .csrf(csrf -> csrf.disable())
                // Nothing is stored on the server between requests: no session, no JSESSIONID
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                // Reads "Authorization: Bearer <token>" and verifies it with our decoder
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.decoder(jwtDecoder).jwtAuthenticationConverter(jwtAuthConverter()))
                        // Missing, invalid or expired token: 401 with a JSON body
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // Chain 3: public endpoints (login, register, token, health): no
    // authentication.
    @Bean
    @Order(3)
    SecurityFilterChain publicAllowEndpointChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/auth/**", "/api/health",
                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")

                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    // Chain 4: everything else is denied. It has no securityMatcher, so it matches
    // ANY request and must stay LAST.
    @Bean
    @Order(4)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().denyAll());
        return http.build();
    }

    private JwtAuthenticationConverter jwtAuthConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles"); // read this claim, not "scope"
        authorities.setAuthorityPrefix("ROLE_"); // USER -> ROLE_USER
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
