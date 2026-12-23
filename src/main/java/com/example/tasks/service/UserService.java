package com.example.tasks.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tasks.entity.UserEntity;
import com.example.tasks.exception.DuplicateEmailException;
import com.example.tasks.exception.UserNotFoundException;
import com.example.tasks.model.User;
import com.example.tasks.model.UserRequest;
import com.example.tasks.model.Auth.AddRoleRequest;
import com.example.tasks.model.Auth.AddRoleResponse;
import com.example.tasks.model.Auth.GetRoleResponse;
import com.example.tasks.repository.UserJpaRepository;

@Service
public class UserService {

    private final UserJpaRepository repository;

    public UserService(UserJpaRepository repository) {
        this.repository = repository;
    }

    private static User toDto(UserEntity e) {
        return new User(e.getId(), e.getName(), e.getEmail(), e.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repository.findAll(Sort.by("name", "id")).stream()
                .map(UserService::toDto)
                .toList();
    } // all users, sorted by name

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return toDto(repository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(null, email)));
    } // or throw "not found"

    @Transactional
    public User update(UserRequest req, String userEmail) {
        UserEntity user = repository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException(null, userEmail));
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        user.setName(req.name().trim());
        user.setEmail(email);
        try {
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateEmailException(email);
        }
        return toDto(user);
    }// change fields, or throw

    @Transactional
    public AddRoleResponse addRoles(AddRoleRequest req) {
        var email = req.email();
        UserEntity user = repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(null, email));

        Set<String> requested = req.roles().stream().map((r) -> r.name()).collect(Collectors.toSet());
        if (user.getRoles().containsAll(requested)) {
            return new AddRoleResponse(true, "User Already has this Role");
        }

        user.getRoles().addAll(requested);
        return new AddRoleResponse(false, "Successfully Added The Role");

    }// change fields, or throw

    public GetRoleResponse getRoles(String email) {
        UserEntity user = repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(null, email));
        var roles = user.getRoles();

        return new GetRoleResponse(roles);
    }// change fields, or throw
}
