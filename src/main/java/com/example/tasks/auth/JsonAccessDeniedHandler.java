package com.example.tasks.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

// 403 from the security filters: a missing or wrong CSRF token, or (later) a role the user lacks.
// Like the 401 entry point, it runs before Spring MVC, so we write the JSON ourselves.
@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    private static final String BODY = "{\"code\":\"FORBIDDEN\",\"message\":\"Access denied\"}";

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(BODY);
    }
}
