package com.example.tasks.model;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {}
