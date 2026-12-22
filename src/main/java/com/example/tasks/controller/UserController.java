package com.example.tasks.controller;

import com.example.tasks.model.User;
import com.example.tasks.model.UserRequest;
import com.example.tasks.service.UserService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jwt/users")
public class UserController {

    private final UserService service;

    @Autowired
    public UserController(UserService service) {
        this.service = service;
    }
    
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    // Todo: add super admin role
    @GetMapping
    public List<User> all() {
        return service.findAll();
    }

    @GetMapping("/me")
    public User one(Authentication authentication) {
        return service.findByEmail(authentication.getName());
    }

    @PutMapping("/me")
    public User update(@Valid @RequestBody UserRequest req, Authentication authentication) {
        return service.update(req, authentication.getName());
    }
}
