package com.josh.todoagenda.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.josh.todoagenda.domain.Todo;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // Find by title (case-insensitive contains)
    Optional<Todo> findByTitleContainingIgnoreCase(String title);

    // Find all incomplete todos
    List<Todo> findByCompletedIsFalse();

    // Count completed todos
    long countByCompletedIsTrue();

    // Explicit query methods for completed/active filtering
    boolean existsByCompletedIsTrue();

    List<Todo> findByCompletedIsTrue();

    // Find todos due before a specific date and not completed
    List<Todo> findByDueDateBeforeAndCompletedIsFalse(LocalDateTime date);
}