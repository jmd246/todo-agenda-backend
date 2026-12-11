package com.josh.todoagenda.service;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.josh.todoagenda.domain.Todo;  
import com.josh.todoagenda.repository.TodoRepository;  
@Service
public class TodoService{
    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    //create
    public Optional<Todo> create(Todo todo) {
        if(todo == null) throw new IllegalArgumentException("Todo cannot be null");
        if(todo.getTitle() == null) throw new IllegalArgumentException("Title cannot be null");
        if(todo.getDescription() == null) throw new IllegalArgumentException("Description cannot be null");
        if(todo.getDueDate() == null) throw new IllegalArgumentException("Due date cannot be null");
        return Optional.of(todoRepository.save(todo));
    }

    //read
    public Optional<Todo> findById(Long id) {
        return todoRepository.findById(id);
    }
    public Optional<List<Todo>> findAll() {
        return Optional.of(todoRepository.findAll());
    }
    public Optional<List<Todo>> findByCompleted(boolean completed) {
        return Optional.of(todoRepository.findByCompletedIsTrue());
    }
    public void deleteById(Long id) {
        todoRepository.deleteById(id);
    }
    //one
    //many
    //update
    //delete
}