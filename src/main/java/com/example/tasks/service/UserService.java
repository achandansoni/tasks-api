package com.example.tasks.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tasks.entity.UserEntity;
import com.example.tasks.exception.DuplicateEmailException;
import com.example.tasks.exception.UserNotFoundException;
import com.example.tasks.model.User;
import com.example.tasks.model.UserRequest;
import com.example.tasks.repository.UserJpaRepository;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserJpaRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserJpaRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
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
    public User create(UserRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        var passwordHash = passwordEncoder.encode(req.password());

        try {
            UserEntity createdUser = repository.saveAndFlush(new UserEntity(req.name().trim(), email, passwordHash));
            // saveAndFlush sends the INSERT now, so a duplicate fails inside this method
            return toDto(createdUser);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateEmailException(email);
        }

    } // save, or throw "duplicate email"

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
}
