package com.example.tasks.service;

import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong();
    private final NotificationService notifier;

    // Plain constructor, e.g. for unit tests without Spring
    public TaskService() {
        this.notifier = null;
    }

    // With two constructors Spring needs @Autowired to know which one to use.
    // Without it, Spring picks the no-arg constructor and notifier stays null.
    @Autowired
    public TaskService(NotificationService notifier) {
        this.notifier = notifier;
    }

    public List<Task> findAll() {
        return tasks.values().stream().sorted((a, b) -> Long.compare(a.id(), b.id())).toList();
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task create(TaskRequest req) {
        var task = new Task(seq.incrementAndGet(), req.title(), req.done());
        tasks.put(task.id(), task);
        if (notifier != null) notifier.taskCreated(task);
        return task;
    }

    public Optional<Task> update(Long id, TaskRequest req) {
        if (!tasks.containsKey(id)) return Optional.empty();
        var task = new Task(id, req.title(), req.done());
        tasks.put(id, task);
        return Optional.of(task);
    }

    public boolean delete(Long id) {
        return tasks.remove(id) != null;
    }
}
