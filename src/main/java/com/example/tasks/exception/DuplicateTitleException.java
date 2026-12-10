package com.example.tasks.exception;

import org.springframework.http.HttpStatus;

public class DuplicateTitleException extends ApiException {

    public DuplicateTitleException(String title) {
        super(HttpStatus.CONFLICT, "DUPLICATE_TITLE", "A task with title '" + title + "' already exists");
    }
}
