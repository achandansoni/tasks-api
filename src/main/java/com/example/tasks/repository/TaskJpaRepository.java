package com.example.tasks.repository;

import com.example.tasks.entity.TaskEntity;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

  // Derived query: Spring builds "WHERE done = ?" from the method name
  Page<TaskEntity> findByDone(boolean done, Pageable pageable);

  // Derived query: "WHERE upper(title) LIKE upper('%' || ? || '%')"
  Page<TaskEntity> findByTitleContainingIgnoreCase(String text, Pageable pageable);

  // JPQL: written against the entity (TaskEntity, title), not the table.
  // q is a LIKE pattern body already escaped by the caller; dones is [true],
  // [false] or [true, false].
  @EntityGraph(attributePaths = "user")
  @Query("""
      select t from TaskEntity t
      where t.done in :dones
        and lower(t.title) like lower(concat('%', :q, '%')) escape '\\'
      """)
  Page<TaskEntity> filter(@Param("q") String q, @Param("dones") Collection<Boolean> dones, Pageable pageable);
}
