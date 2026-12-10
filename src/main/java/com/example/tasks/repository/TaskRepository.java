package com.example.tasks.repository;

import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TaskRepository {

    private final JdbcClient jdbc;

    public TaskRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Task> findAll() {
        return jdbc.sql("SELECT id, title, done FROM tasks ORDER BY id")
                .query(Task.class)
                .list();
    }

    public Optional<Task> findById(UUID id) {
        return jdbc.sql("SELECT id, title, done FROM tasks WHERE id = :id")
                .param("id", id)
                .query(Task.class)
                .optional();
    }

    public Task insert(TaskRequest req) {
        return jdbc.sql("INSERT INTO tasks (title, done) VALUES (:title, :done) RETURNING id, title, done")
                .param("title", req.title())
                .param("done", req.done())
                .query(Task.class)
                .single();
    }

    public Optional<Task> update(UUID id, TaskRequest req) {
        return jdbc.sql("UPDATE tasks SET title = :title, done = :done WHERE id = :id RETURNING id, title, done")
                .param("id", id)
                .param("title", req.title())
                .param("done", req.done())
                .query(Task.class)
                .optional();
    }

    public boolean delete(UUID id) {
        return jdbc.sql("DELETE FROM tasks WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }
}
