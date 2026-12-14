package com.example.tasks.repository;

import com.example.tasks.entity.TaskEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

    // Derived query: Spring builds "WHERE done = ?" from the method name
    Page<TaskEntity> findByDone(boolean done, Pageable pageable);
}
