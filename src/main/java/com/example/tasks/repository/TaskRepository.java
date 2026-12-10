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

    // The WHERE fragment is one of two fixed strings, never user input, so this is injection-safe.
    // The values (done, limit, offset) are always bound as parameters.
    public List<Task> findPage(Boolean done, int limit, int offset) {
        String where = done == null ? "" : " WHERE done = :done";
        var query = jdbc.sql("SELECT id, title, done FROM tasks" + where
                + " ORDER BY title, id LIMIT :limit OFFSET :offset");
        if (done != null) {
            query = query.param("done", done);
        }
        return query.param("limit", limit)
                .param("offset", offset)
                .query(Task.class)
                .list();
    }

    public long count(Boolean done) {
        String where = done == null ? "" : " WHERE done = :done";
        var query = jdbc.sql("SELECT count(*) FROM tasks" + where);
        if (done != null) {
            query = query.param("done", done);
        }
        return query.query(Long.class).single();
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
