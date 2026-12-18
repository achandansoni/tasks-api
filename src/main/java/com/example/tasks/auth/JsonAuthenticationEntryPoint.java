package com.example.tasks.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

// Runs inside the security filter, before Spring MVC, so @RestControllerAdvice never sees this error.
// It writes the same {code, message} shape as ErrorResponse. Fixed text, so no JSON escaping is needed.
@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final String BODY = "{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication is required\"}";

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(BODY);
    }
}
