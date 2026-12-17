package com.example.tasks.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends ApiException {

    public UserNotFoundException(UUID id, String email) {
        super(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User " + id + email + " not found");
    }
}
