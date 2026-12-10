package com.josh.todoagenda.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.josh.todoagenda.domain.Todo;
import com.josh.todoagenda.repository.TodoRepository;

@Service
public class ReminderService {

    private static final Logger LOG = LoggerFactory.getLogger(ReminderService.class);

    private final TodoRepository todoRepository;

    @Value("${app.reminders.polling.interval-ms:1800000}")
    private long pollingIntervalMs;

    @Value("${app.reminders.cooldown.seconds:3600}")
    private int cooldownSeconds;

    public ReminderService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // Run at configurable interval (default: 30 minutes)
    // Only sends reminders for todos that haven't been reminded within cooldown period
    @Scheduled(fixedDelayString = "${app.reminders.polling.interval-ms:1800000}")
    @Transactional
    public void checkDueTodos() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cooldownThreshold = now.minusSeconds(cooldownSeconds);
        List<Todo> dueTodos = todoRepository.findByDueDateBeforeAndCompletedIsFalse(now);

        for (Todo todo : dueTodos) {
            // Prevent the same Todo from generating repeated reminders within cooldown period
            if (todo.getLastReminderSent() == null ||
                todo.getLastReminderSent().isBefore(cooldownThreshold)) {
                
                // Logic would go here to send email/push notification
                LOG.info("REMINDER: Todo due - ID: {}, Title: {}, Due Date: {}",
                        todo.getId(), todo.getTitle(), todo.getDueDate());
                
                // Update the last reminder sent timestamp
                // This change will be persisted automatically by JPA when the transaction commits
                todo.setLastReminderSent(now);
            }
        }
        
        LOG.debug("checkDueTodos completed - processed {} todos", dueTodos.size());
    }

    // Additional method to manually trigger reminders
    @Transactional
    public void triggerReminders() {
        checkDueTodos();
    }
}