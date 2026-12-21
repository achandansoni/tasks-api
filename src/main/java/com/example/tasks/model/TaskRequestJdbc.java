package com.example.tasks.model;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record TaskRequestJdbc(@NotBlank String title, boolean done, UUID userId) {
}
