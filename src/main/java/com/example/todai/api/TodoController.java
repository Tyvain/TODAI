package com.example.todai.api;

import com.example.todai.api.dto.CreateTodoRequest;
import com.example.todai.api.dto.TodoDto;
import com.example.todai.api.dto.UpdateTodoRequest;
import com.example.todai.data.Todo;
import com.example.todai.data.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todos", description = "CRUD API for Todo items")
@Validated
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    @Operation(summary = "List todos", description = "Returns all todos, or filter by status")
    @ApiResponse(responseCode = "200", description = "Todos listed",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TodoDto.class)))
    public List<TodoDto> list(
            @Parameter(description = "Filter by status")
            @RequestParam(value = "filter", required = false)
            String filter) {
        List<Todo> result;
        if ("active".equalsIgnoreCase(filter)) {
            result = todoService.findActive();
        } else if ("completed".equalsIgnoreCase(filter)) {
            result = todoService.findCompleted();
        } else {
            result = todoService.findAll();
        }
        return result.stream().map(TodoDto::of).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get todo", description = "Fetch a single todo by id")
    @ApiResponse(responseCode = "200", description = "Todo found",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TodoDto.class)))
    @ApiResponse(responseCode = "404", description = "Todo not found")
    public TodoDto get(@PathVariable("id") Long id) {
        Todo t = todoService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found"));
        return TodoDto.of(t);
    }

    @PostMapping
    @Operation(summary = "Create todo", description = "Create a new todo")
    @ApiResponse(responseCode = "201", description = "Todo created",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TodoDto.class)))
    public ResponseEntity<TodoDto> create(@Valid @RequestBody CreateTodoRequest request) {
        Todo saved = todoService.create(request.text());
        return ResponseEntity.status(HttpStatus.CREATED).body(TodoDto.of(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update todo", description = "Update text and/or completed status")
    @ApiResponse(responseCode = "200", description = "Todo updated",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TodoDto.class)))
    @ApiResponse(responseCode = "404", description = "Todo not found")
    public TodoDto update(@PathVariable("id") Long id, @Valid @RequestBody UpdateTodoRequest request) {
        // Ensure it exists
        Todo existing = todoService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found"));

        if (request.text() != null) {
            existing = todoService.updateText(id, request.text());
        }
        if (request.completed() != null) {
            existing = todoService.setCompleted(id, request.completed());
        }
        // Fetch latest state
        Todo latest = todoService.findById(id).orElse(existing);
        return TodoDto.of(latest);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete todo", description = "Delete a single todo by id")
    @ApiResponse(responseCode = "204", description = "Todo deleted")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        todoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/completed")
    @Operation(summary = "Clear completed", description = "Delete all completed todos")
    @ApiResponse(responseCode = "204", description = "Completed todos cleared")
    public ResponseEntity<Void> clearCompleted() {
        todoService.clearCompleted();
        return ResponseEntity.noContent().build();
    }
}