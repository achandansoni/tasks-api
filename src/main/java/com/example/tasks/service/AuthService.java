package com.example.tasks.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tasks.entity.UserEntity;
import com.example.tasks.exception.DuplicateEmailException;
import com.example.tasks.exception.InvalidCredentialsException;
import com.example.tasks.model.LoginRequest;
import com.example.tasks.model.RegistrationRequest;
import com.example.tasks.model.RegistrationResponse;
import com.example.tasks.repository.UserJpaRepository;

@Service
public class AuthService {

    private final UserJpaRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserJpaRepository repository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public RegistrationResponse register(RegistrationRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        var passwordHash = passwordEncoder.encode(req.password());
        var newUser = new UserEntity(req.name().trim(), email, passwordHash);
        newUser.getRoles().add("USER");

        try {
            UserEntity createdUser = repository.saveAndFlush(newUser);
            // saveAndFlush sends the INSERT now, so a duplicate fails inside this method
            return new RegistrationResponse(createdUser.getName(), createdUser.getEmail());
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateEmailException(email);
        }

    }

    @Transactional(readOnly = true)
    public Authentication authenticate(LoginRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        try {
            // Spring loads the user (DbUserDetailsService) and compares the password hash
            // for us
            return authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, req.password()));
        } catch (BadCredentialsException e) {
            // An unknown email and a wrong password both end up here, so they get the same
            // answer.
            // Anything else (e.g. the database is down) is not caught and reaches the error
            // handler.
            throw new InvalidCredentialsException();
        }
    }

}
