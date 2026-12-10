package com.example.tasks.service;

import com.example.tasks.exception.TaskNotFoundException;
import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.repository.AuditRepository;
import com.example.tasks.repository.TaskRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public Task findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional
    public Task create(TaskRequest req) {
        var task = repository.insert(req);
        // TEMPORARY demo: simulate a crash between the two writes
        if (req.title().contains("fail")) {
            throw new IllegalStateException("Simulated failure after task insert");
        }
        auditRepository.log(task.id(), "CREATED");
        notifier.taskCreated(task);
        return task;
    }

    public Task update(UUID id, TaskRequest req) {
        return repository.update(id, req).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public void delete(UUID id) {
        if (!repository.delete(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
