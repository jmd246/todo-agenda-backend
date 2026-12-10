package com.josh.todoagenda.repository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.josh.todoagenda.domain.Todo;

@DataJpaTest
class TodoRepositoryIntegrationTest {

    @Autowired
    private TodoRepository todoRepository;

    @Test
    @DisplayName("Should exclude completed todos from findByDueDateBeforeAndCompletedIsFalse")
    void shouldExcludeCompletedTodosFromQuery() {
        // Arrange: Create and save todos
        Todo pendingTodo = new Todo("Pending Task");
        pendingTodo.setDueDate(LocalDateTime.now().minusHours(2));
        pendingTodo.setCompleted(false);
        todoRepository.save(pendingTodo);

        Todo completedTodo = new Todo("Completed Task");
        completedTodo.setDueDate(LocalDateTime.now().minusHours(2));
        completedTodo.setCompleted(true);
        todoRepository.save(completedTodo);

        Todo futureTodo = new Todo("Future Task");
        futureTodo.setDueDate(LocalDateTime.now().plusHours(2));
        futureTodo.setCompleted(false);
        todoRepository.save(futureTodo);

        // Act: Query for due todos that are not completed
        LocalDateTime now = LocalDateTime.now();
        List<Todo> result = todoRepository.findByDueDateBeforeAndCompletedIsFalse(now);

        // Assert: Only the pending todo should be returned
        assertThat(result).hasSize(1);
        assertThat(result).extracting(Todo::getTitle)
                .containsExactly("Pending Task");
        
        // Verify completed todo is NOT in results
        boolean completedInResults = result.stream()
                .anyMatch(t -> t.getTitle().equals("Completed Task"));
        assertThat(completedInResults).isFalse();
    }

    @Test
    @DisplayName("Should return empty list when no todos match criteria")
    void shouldReturnEmptyWhenNoTodosMatch() {
        // Arrange: Create only a completed todo
        Todo completedTodo = new Todo("Completed Only");
        completedTodo.setDueDate(LocalDateTime.now().minusHours(2));
        completedTodo.setCompleted(true);
        todoRepository.save(completedTodo);

        // Act
        List<Todo> result = todoRepository.findByDueDateBeforeAndCompletedIsFalse(LocalDateTime.now());

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should include todos with null lastReminderSent")
    void shouldIncludeTodosWithNullLastReminderSent() {
        // Arrange: Create a todo with null lastReminderSent
        Todo newTodo = new Todo("New Task");
        newTodo.setDueDate(LocalDateTime.now().minusHours(2));
        newTodo.setCompleted(false);
        newTodo.setLastReminderSent(null);
        todoRepository.save(newTodo);

        // Act
        List<Todo> result = todoRepository.findByDueDateBeforeAndCompletedIsFalse(LocalDateTime.now());

        // Assert: Should include todos regardless of lastReminderSent value
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLastReminderSent()).isNull();
    }
}
