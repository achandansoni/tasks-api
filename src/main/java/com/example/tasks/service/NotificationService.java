package com.example.tasks.service;

import com.example.tasks.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void taskCreated(Task task) {
        log.info("Notification: task created -> {}", task);
    }
}
