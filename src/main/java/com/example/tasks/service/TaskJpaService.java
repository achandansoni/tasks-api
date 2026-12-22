package com.example.tasks.service;

import com.example.tasks.entity.TaskEntity;
import com.example.tasks.entity.UserEntity;
import com.example.tasks.exception.DuplicateTitleException;
import com.example.tasks.exception.TaskNotFoundException;
import com.example.tasks.exception.UserNotFoundException;
import com.example.tasks.model.PageResponse;
import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.repository.TaskJpaRepository;
import com.example.tasks.repository.UserJpaRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskJpaService {

    private final TaskJpaRepository repository;
    private final UserJpaRepository userRepository;

    public TaskJpaService(TaskJpaRepository repository, UserJpaRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<Task> findAll(Boolean done, String q, int page, int size, String email) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title", "id"));
        // Never pass null to the query: Postgres can't infer the type of a null
        // parameter
        List<Boolean> dones = done == null ? List.of(true, false) : List.of(done);
        String pattern = q == null ? "" : escapeLike(q.trim());
        Page<TaskEntity> result = repository.filter(pattern, dones, email, pageable);
        return new PageResponse<>(
                result.map(TaskJpaService::toDto).getContent(), page, size, result.getTotalElements());
    }

    // LIKE treats % and _ as wildcards, so user input must have them escaped
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    @Transactional(readOnly = true)
    public PageResponse<Task> search(String q, int page, int size, String email) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title", "id"));
        Page<TaskEntity> result = repository.findByTitleContainingIgnoreCaseAndUserEmail(q, email, pageable);
        return new PageResponse<>(
                result.map(TaskJpaService::toDto).getContent(), page, size, result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Task findById(UUID id, String email) {
        return toDto(find(id, email));
    }

    @Transactional
    public Task create(TaskRequest req, String email) {
        UserEntity user = findUserByEmail(email);
        try {
            // saveAndFlush sends the INSERT now, so a duplicate fails inside this method
            return toDto(repository.saveAndFlush(new TaskEntity(req.title(), req.done(), user)));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateTitleException(req.title());
        }
    }

    @Transactional
    public Task update(UUID id, TaskRequest req, String email) {
        TaskEntity entity = repository.findByIdAndUserEmail(id, email).orElseThrow(() -> new TaskNotFoundException(id));

        try {
            entity.setTitle(req.title());
            entity.setDone(req.done());
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateTitleException(req.title());
        }
        return toDto(entity);
    }

    @Transactional
    public void delete(UUID id, String email) {
        repository.delete(find(id, email));
    }

    private TaskEntity find(UUID id, String email) {
        return repository.findByIdAndUserEmail(id, email).orElseThrow(() -> new TaskNotFoundException(id));
    }

    // Turns an unknown owner into a clean 404 instead of a foreign key error
    private UserEntity findUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(null, email));
    }

    private static Task toDto(TaskEntity e) {
        return new Task(e.getId(), e.getTitle(), e.isDone(), e.getCreatedAt(), e.getUser().getName(),
                e.getUser().getEmail());
    }
}
