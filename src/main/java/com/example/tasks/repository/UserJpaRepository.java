package com.example.tasks.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.Optional;

import com.example.tasks.entity.UserEntity;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmail(String email);   // login lookups
    boolean existsByEmail(String email);              // quick duplicate check
}
