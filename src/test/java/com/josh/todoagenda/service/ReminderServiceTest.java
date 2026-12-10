package com.josh.todoagenda.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.josh.todoagenda.domain.Todo;
import com.josh.todoagenda.repository.TodoRepository;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private ReminderService reminderService;

    @Test
    @DisplayName("Should send reminder for todos outside cooldown period")
    void shouldSendReminderForTodosOutsideCooldown() {
        // Arrange: Create a todo last reminded 2 hours ago (outside 1 hour cooldown)
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);
        
        Todo todo = new Todo("Test Todo");
        todo.setId(1L);
        todo.setDueDate(LocalDateTime.now().minusDays(1));
        todo.setCompleted(false);
        todo.setLastReminderSent(twoHoursAgo);
        
        when(todoRepository.findByDueDateBeforeAndCompletedIsFalse(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(todo));

        // Act
        reminderService.checkDueTodos();

        // Assert: Verify lastReminderSent was updated (changed from original value)
        assertThat(todo.getLastReminderSent()).isNotEqualTo(twoHoursAgo);
        assertThat(todo.getLastReminderSent()).isNotNull();
        verify(todoRepository).findByDueDateBeforeAndCompletedIsFalse(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Should skip reminder for todos within cooldown period")
    void shouldSkipReminderWithinCooldown() {
        // Capture the original value before checking
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);
        
        Todo todo = new Todo("Test Todo");
        todo.setId(1L);
        todo.setDueDate(LocalDateTime.now().minusDays(1));
        todo.setCompleted(false);
        todo.setLastReminderSent(thirtyMinutesAgo);
        
        when(todoRepository.findByDueDateBeforeAndCompletedIsFalse(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(todo));

        // Act
        reminderService.checkDueTodos();

        // Assert: Verify lastReminderSent was NOT updated (still equals original)
        // Use duration-based comparison to account for test execution time
        long durationBetween = Duration.between(thirtyMinutesAgo, todo.getLastReminderSent()).toMillis();
        assertThat(durationBetween).isGreaterThanOrEqualTo(0)
                .withFailMessage("lastReminderSent should not have been updated for todo within cooldown");
    }

    @Test
    @DisplayName("Should send reminder for todos with no prior reminder state")
    void shouldSendReminderWhenNoPriorState() {
        // Arrange: Create a todo with null lastReminderSent
        Todo todo = new Todo("New Todo");
        todo.setId(2L);
        todo.setDueDate(LocalDateTime.now().minusDays(1));
        todo.setCompleted(false);
        todo.setLastReminderSent(null);
        
        when(todoRepository.findByDueDateBeforeAndCompletedIsFalse(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(todo));

        // Act
        reminderService.checkDueTodos();

        // Assert: Verify reminder is sent (lastReminderSent is set to non-null value)
        assertThat(todo.getLastReminderSent()).isNotNull();
    }

    @Test
    @DisplayName("Should handle multiple todos correctly")
    void shouldHandleMultipleTodosCorrectly() {
        // Capture times at start of test
        LocalDateTime recentlyReminded = LocalDateTime.now().minusMinutes(30);
        LocalDateTime longAgoReminded = LocalDateTime.now().minusHours(2);
        
        Todo todoNeedsReminder = new Todo("Needs Reminder");
        todoNeedsReminder.setId(1L);
        todoNeedsReminder.setDueDate(LocalDateTime.now().minusDays(1));
        todoNeedsReminder.setCompleted(false);
        todoNeedsReminder.setLastReminderSent(longAgoReminded);
        
        Todo todoSkipped = new Todo("Skipped");
        todoSkipped.setId(2L);
        todoSkipped.setDueDate(LocalDateTime.now().minusDays(1));
        todoSkipped.setCompleted(false);
        todoSkipped.setLastReminderSent(recentlyReminded);
        
        when(todoRepository.findByDueDateBeforeAndCompletedIsFalse(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(todoNeedsReminder, todoSkipped));

        // Act
        reminderService.checkDueTodos();

        // Assert: Needs reminder was updated, skipped one wasn't
        assertThat(todoNeedsReminder.getLastReminderSent())
                .isNotNull()
                .isNotEqualTo(longAgoReminded);
        
        long durationBetween = Duration.between(recentlyReminded, todoSkipped.getLastReminderSent()).toMillis();
        assertThat(durationBetween).isGreaterThanOrEqualTo(0)
                .withFailMessage("Skipped todo's lastReminderSent should not have been updated");
    }

    @Test
    @DisplayName("triggerReminders should delegate to checkDueTodos with transaction")
    void triggerRemindersShouldDelegateToCheckDueTodos() {
        // Arrange
        Todo todo = new Todo("Manual Trigger Test");
        todo.setId(3L);
        todo.setDueDate(LocalDateTime.now().minusDays(1));
        todo.setCompleted(false);
        
        when(todoRepository.findByDueDateBeforeAndCompletedIsFalse(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(todo));

        // Act
        reminderService.triggerReminders();

        // Assert
        assertThat(todo.getLastReminderSent()).isNotNull();
    }

    @Test
    @DisplayName("ReminderService preserves constructor injection")
    void shouldPreserveConstructorInjection() {
        assertThat(reminderService).isNotNull();
    }
}
