package com.example.tasks.service;

import com.example.tasks.exception.DuplicateTitleException;
import com.example.tasks.exception.TaskNotFoundException;
import com.example.tasks.model.PageResponse;
import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.repository.AuditRepository;
import com.example.tasks.repository.TaskRepository;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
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

    public PageResponse<Task> findAll(Boolean done, int page, int size) {
        var items = repository.findPage(done, size, page * size);
        return new PageResponse<>(items, page, size, repository.count(done));
    }

    public Task findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional
    public Task create(TaskRequest req) {
        Task task;
        try {
            task = repository.insert(req);
        } catch (DuplicateKeyException e) {
            throw new DuplicateTitleException(req.title());
        }
        auditRepository.log(task.id(), "CREATED");
        notifier.taskCreated(task);
        return task;
    }

    public Task update(UUID id, TaskRequest req) {
        try {
            return repository.update(id, req).orElseThrow(() -> new TaskNotFoundException(id));
        } catch (DuplicateKeyException e) {
            throw new DuplicateTitleException(req.title());
        }
    }

    public void delete(UUID id) {
        if (!repository.delete(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
