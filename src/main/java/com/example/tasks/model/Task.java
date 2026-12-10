package com.example.tasks.model;

import java.util.UUID;

public record Task(UUID id, String title, boolean done) {}
