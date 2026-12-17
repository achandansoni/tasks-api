package com.example.tasks.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
                @NotBlank @Size(max = 100) String name,
                @NotBlank @Email @Size(max = 72) String email, @NotBlank @Size(min = 8, max = 256) String password) {
}
