package com.example.tasks.repository;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AuditRepository {

    private final JdbcClient jdbc;

    public AuditRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void log(UUID taskId, String action) {
        jdbc.sql("INSERT INTO audit_log (task_id, action) VALUES (:taskId, :action)")
                .param("taskId", taskId)
                .param("action", action)
                .update();
    }
}
