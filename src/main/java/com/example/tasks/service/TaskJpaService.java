package com.example.tasks.service;

import com.example.tasks.entity.TaskEntity;
import com.example.tasks.exception.DuplicateTitleException;
import com.example.tasks.exception.TaskNotFoundException;
import com.example.tasks.model.PageResponse;
import com.example.tasks.model.Task;
import com.example.tasks.model.TaskRequest;
import com.example.tasks.repository.TaskJpaRepository;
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

    public TaskJpaService(TaskJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<Task> findAll(Boolean done, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title", "id"));
        Page<TaskEntity> result = done == null
                ? repository.findAll(pageable)
                : repository.findByDone(done, pageable);
        return new PageResponse<>(
                result.map(TaskJpaService::toDto).getContent(), page, size, result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Task findById(UUID id) {
        return toDto(find(id));
    }

    @Transactional
    public Task create(TaskRequest req) {
        try {
            // saveAndFlush sends the INSERT now, so a duplicate fails inside this method
            return toDto(repository.saveAndFlush(new TaskEntity(req.title(), req.done())));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateTitleException(req.title());
        }
    }

    @Transactional
    public Task update(UUID id, TaskRequest req) {
        TaskEntity entity = find(id);
        // No save() call needed: Hibernate sees these changes (dirty checking) and writes an UPDATE
        entity.setTitle(req.title());
        entity.setDone(req.done());
        try {
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateTitleException(req.title());
        }
        return toDto(entity);
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(find(id));
    }

    private TaskEntity find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    private static Task toDto(TaskEntity e) {
        return new Task(e.getId(), e.getTitle(), e.isDone(), e.getCreatedAt());
    }
}
