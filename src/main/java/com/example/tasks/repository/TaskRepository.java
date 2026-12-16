package com.example.tasks.repository;

import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TaskRepository {

    // One projection, one join and one mapper shared by every query, so they can't drift apart.
    private static final String PROJECTION =
            "t.id, t.title, t.done, t.created_at, t.user_id, u.name AS creator_name, u.email AS creator_email";
    private static final String JOIN_USERS = " JOIN users u ON u.id = t.user_id";

    // Explicit mapping: column name -> record component, no name guessing.
    // timestamptz is read as OffsetDateTime (the portable JDBC type) and converted to Instant.
    private static final RowMapper<Task> TASK_MAPPER = (rs, rowNum) -> new Task(
            rs.getObject("id", UUID.class),
            rs.getString("title"),
            rs.getBoolean("done"),
            rs.getObject("created_at", OffsetDateTime.class).toInstant(),
            rs.getObject("user_id", UUID.class),
            rs.getString("creator_name"),
        rs.getString("creator_email"));

    private final JdbcClient jdbc;

    public TaskRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // The WHERE fragment is one of two fixed strings, never user input, so this is injection-safe.
    // The values (done, limit, offset) are always bound as parameters.
    public List<Task> findPage(Boolean done, int limit, int offset) {
        String where = done == null ? "" : " WHERE t.done = :done";
        var query = jdbc.sql("SELECT " + PROJECTION + " FROM tasks t" + JOIN_USERS + where
                + " ORDER BY t.title, t.id LIMIT :limit OFFSET :offset");
        if (done != null) {
            query = query.param("done", done);
        }
        return query.param("limit", limit)
                .param("offset", offset)
                .query(TASK_MAPPER)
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
        return jdbc.sql("SELECT " + PROJECTION + " FROM tasks t" + JOIN_USERS + " WHERE t.id = :id")
                .param("id", id)
                .query(TASK_MAPPER)
                .optional();
    }

    // INSERT/UPDATE can't join, so they run in a CTE and the outer SELECT adds the owner's name
    public Task insert(TaskRequest req) {
        return jdbc.sql("WITH t AS (INSERT INTO tasks (title, done, user_id) VALUES (:title, :done, :userId) RETURNING *)"
                + " SELECT " + PROJECTION + " FROM t" + JOIN_USERS)
                .param("title", req.title())
                .param("done", req.done())
                .param("userId", req.userId())
                .query(TASK_MAPPER)
                .single();
    }

    public Optional<Task> update(UUID id, TaskRequest req) {
        return jdbc.sql("WITH t AS (UPDATE tasks SET title = :title, done = :done, user_id = :userId WHERE id = :id RETURNING *)"
                + " SELECT " + PROJECTION + " FROM t" + JOIN_USERS)
                .param("id", id)
                .param("title", req.title())
                .param("done", req.done())
                .param("userId", req.userId())
                .query(TASK_MAPPER)
                .optional();
    }

    public boolean delete(UUID id) {
        return jdbc.sql("DELETE FROM tasks WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }
}
