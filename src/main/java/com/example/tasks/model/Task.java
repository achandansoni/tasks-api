package com.example.tasks.model;

import java.time.Instant;
import java.util.UUID;

public record Task(UUID id, String title, boolean done, Instant createdAt, UUID userId, String creatorName, String creatorEmail) {}
