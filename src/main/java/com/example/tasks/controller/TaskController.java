package com.example.tasks.controller;

import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;
    
    @Autowired 
    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    public List<Task> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> one(@PathVariable UUID id) {
        return ResponseEntity.of(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody TaskRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable UUID id, @Valid @RequestBody TaskRequest req) {
        return ResponseEntity.of(service.update(id, req));
    } @DeleteMapping("/{id}")  public ResponseEntity<Void> delete(@PathVariable UUID id) {
        
        return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
