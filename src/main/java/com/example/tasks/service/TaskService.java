package com.example.tasks.service;

import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.repository.TaskRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final NotificationService notifier;

    public TaskService(TaskRepository repository, NotificationService notifier) {
        this.repository = repository;
        this.notifier = notifier;
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Optional<Task> findById(UUID id) {
        return repository.findById(id);
    }

    public Task create(TaskRequest req) {
        var task = repository.insert(req);
        notifier.taskCreated(task);
        return task;
    }

    public Optional<Task> update(UUID id, TaskRequest req) {
        return repository.update(id, req);
    }

    public boolean delete(UUID id) {
        return repository.delete(id);
    }
}
