package com.example.tasks.model;

import java.time.Instant;

public record LoginResponse(
                String Message, Instant loginTime) {
}
