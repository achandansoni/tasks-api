package com.example.tasks.model;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TaskRequest(@NotBlank String title, boolean done, @NotNull UUID userId) {}
