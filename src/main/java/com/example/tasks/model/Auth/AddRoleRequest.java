package com.example.tasks.model.Auth;

import java.util.List;

import com.example.tasks.enums.Roles;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record AddRoleRequest(
        @NotEmpty String email,
        @NotEmpty @NotNull List<Roles> roles) {
}
