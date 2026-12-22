package com.example.tasks.controller;

import com.example.tasks.model.PageResponse;
import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.service.TaskJpaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jwt/jpa/tasks")
public class TaskJpaController {

    private final TaskJpaService service;

    public TaskJpaController(TaskJpaService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<Task> all(
            @RequestParam(required = false) Boolean done,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size, Authentication authentication) {
        return service.findAll(done, q, page, size, authentication.getName());
    }

    @GetMapping("/search")
    public PageResponse<Task> search(
            @RequestParam @NotBlank String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,Authentication authentication) {
        return service.search(q.trim(), page, size, authentication.getName());
    }

    @GetMapping("/{id}")
    public Task one(@PathVariable UUID id, Authentication authentication) {
        return service.findById(id, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody TaskRequest req, Authentication authentication) {
        return service.create(req, authentication.getName());
    }

    @PutMapping("/{id}")
    public Task update(@PathVariable UUID id, @Valid @RequestBody TaskRequest req, Authentication authentication) {
        return service.update(id, req, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, Authentication authentication) {
        service.delete(id, authentication.getName());

    }
}
