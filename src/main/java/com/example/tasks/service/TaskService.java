package com.example.tasks.service;

import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.repository.AuditRepository;
import com.example.tasks.repository.TaskRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final AuditRepository auditRepository;
    private final NotificationService notifier;

    public TaskService(TaskRepository repository, AuditRepository auditRepository, NotificationService notifier) {
        this.repository = repository;
        this.auditRepository = auditRepository;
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
        auditRepository.log(task.id(), "CREATED");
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
