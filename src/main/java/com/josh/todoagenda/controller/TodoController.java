package com.josh.todoagenda.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.josh.todoagenda.domain.Todo;
import com.josh.todoagenda.repository.TodoRepository;

@RestController
@RequestMapping("/api/todos")
public class TodoController {



    private final TodoRepository todoRepository;
    //constructor injection right here baby
    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // GET /api/todos - Get all todos
    @GetMapping
    public List<Todo> getAllTodos() {
        return todoRepository.findAll().stream().collect(Collectors.toList());
    }

    // GET /api/todos/{id} - Get todo by ID
    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable Long id) {
        Optional<Todo> todo = todoRepository.findById(id);
        return todo.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // POST /api/todos - Create a new todo
    @PostMapping
    public Todo createTodo(@RequestBody Todo todo) {
        // Set default values if not provided
        if (todo.isCompleted() == false) {
            todo.setCompleted(false);
        }
        if (todo.getCreatedDate() == null) {
            todo.setCreatedDate(LocalDateTime.now());
        }
        return todoRepository.save(todo);
    }

    // PUT /api/todos/{id} - Update a todo
    @PutMapping("/{id}")
    public ResponseEntity<Todo> updateTodo(@PathVariable Long id, @RequestBody Todo todoDetails) {
        Optional<Todo> existingTodo = todoRepository.findById(id);

        if (existingTodo.isPresent()) {
            Todo todo = existingTodo.get();
            todo.setTitle(todoDetails.getTitle());
            todo.setDescription(todoDetails.getDescription());
            todo.setCompleted(todoDetails.isCompleted());
            todo.setDueDate(todoDetails.getDueDate());
            Todo updatedTodo = todoRepository.save(todo);
            return ResponseEntity.ok(updatedTodo);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // DELETE /api/todos/{id} - Delete a todo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isPresent()) {
            todoRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // GET /api/todos/completed - Get completed todos
    @GetMapping("/completed")
    public List<Todo> getCompletedTodos() {
        return todoRepository.findByCompletedIsTrue().stream().collect(Collectors.toList());
    }

    // GET /api/todos/active - Get active (incomplete) todos
    @GetMapping("/active")
    public List<Todo> getActiveTodos() {
        return todoRepository.findByCompletedIsFalse().stream().collect(Collectors.toList());
    }
}