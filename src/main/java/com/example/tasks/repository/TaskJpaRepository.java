package com.example.tasks.repository;

import com.example.tasks.entity.TaskEntity;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {


  // Derived query: "WHERE upper(title) LIKE upper('%' || ? || '%')"
  Page<TaskEntity> findByTitleContainingIgnoreCaseAndUserEmail(String text, String email, Pageable pageable);

  // JPQL: written against the entity (TaskEntity, title), not the table.
  // q is a LIKE pattern body already escaped by the caller; dones is [true],
  // [false] or [true, false].
  @EntityGraph(attributePaths = "user")
  @Query("""
      select t from TaskEntity t
      where t.user.email = :email
        and t.done in :dones
        and lower(t.title) like lower(concat('%', :q, '%')) escape '\\'
      """)
  Page<TaskEntity> filter(@Param("q") String q, @Param("dones") Collection<Boolean> dones,
      @Param("email") String email, Pageable pageable);

  Optional<TaskEntity> findByIdAndUserEmail(UUID id, String email);
}
