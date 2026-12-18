package com.example.tasks.controller;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.tasks.auth.JwtTokenService;
import com.example.tasks.model.LoginRequest;
import com.example.tasks.model.LoginResponse;
import com.example.tasks.model.RegistrationRequest;
import com.example.tasks.model.RegistrationResponse;
import com.example.tasks.model.TokenResponse;
import com.example.tasks.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final JwtTokenService jwtTokenService;
    // Stores the logged-in user in the HTTP session
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
    // Invalidates the session and clears the context, then expires the cookie in
    // the browser
    private final LogoutHandler logoutHandler = new CompositeLogoutHandler(
            new SecurityContextLogoutHandler(),
            new CookieClearingLogoutHandler("JSESSIONID"));

    @Autowired
    public AuthController(AuthService service, JwtTokenService jwtTokenService) {
        this.service = service;
        this.jwtTokenService = jwtTokenService;
    }

    // POST, not GET: logging out changes state, and a GET could be triggered by any
    // <img> tag or link prefetch
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        // Ends the session, clears who is logged in, and expires the JSESSIONID cookie.
        // Safe to call when nobody is logged in: it does nothing and still returns 204.
        logoutHandler.logout(request, response, authentication);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(@Valid @RequestBody RegistrationRequest req) {
        return service.register(req);
    }

    @PostMapping("/login")
    public LoginResponse loginWithSession(@Valid @RequestBody LoginRequest req,
            HttpServletRequest request, HttpServletResponse response) {
        // 1. Check the credentials. Throws a 401 if they are wrong.
        Authentication authentication = service.authenticate(req);

        // 2. New session id on login, so an id planted by an attacker beforehand is
        // useless (session fixation)
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        // 3. Remember who this is. Spring Security does not save this for us when we
        // log in from our own
        // controller, so without saveContext the next request would be anonymous again.
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response); // creates the JSESSIONID cookie

        return new LoginResponse("User Logged In SuccessFully", Instant.now());
    }

    // Same password check as the session login, but nothing is stored on the
    // no session, no cookie. The client keeps the token and sends it in the
    // Authorization header.
    @PostMapping("/jwt/login")
    public TokenResponse token(@Valid @RequestBody LoginRequest req) {
        Authentication authentication = service.authenticate(req); // 401 INVALID_CREDENTIALS if wrong
        return jwtTokenService.issue(authentication);
    }

}
