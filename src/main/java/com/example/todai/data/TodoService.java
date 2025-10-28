package com.example.todai.data;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {
    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    public List<Todo> findAll() {
        return repository.findAll();
    }

    public List<Todo> findActive() {
        return repository.findByCompleted(false);
    }

    public List<Todo> findCompleted() {
        return repository.findByCompleted(true);
    }

    public long countActive() {
        return repository.countByCompleted(false);
    }

    public Todo create(String text) {
        Todo t = new Todo(text);
        return repository.save(t);
    }

    public Todo updateText(Long id, String newText) {
        return repository.findById(id).map(t -> {
            t.setText(newText);
            return repository.save(t);
        }).orElse(null);
    }

    public Todo setCompleted(Long id, boolean completed) {
        return repository.findById(id).map(t -> {
            t.setCompleted(completed);
            return repository.save(t);
        }).orElse(null);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public void clearCompleted() {
        repository.deleteByCompleted(true);
    }

    public java.util.Optional<Todo> findById(Long id) {
        return repository.findById(id);
    }
}