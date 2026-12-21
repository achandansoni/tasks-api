package com.example.tasks.model;

import jakarta.validation.constraints.NotBlank;

public record TaskRequest(@NotBlank String title, boolean done) {}
