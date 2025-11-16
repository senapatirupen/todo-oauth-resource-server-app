package com.example.todo.auth.controller;

import com.example.todo.auth.entity.Todo;
import com.example.todo.auth.entity.TodoDto;
import com.example.todo.auth.repository.TodoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final TodoRepository todoRepository;

    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // Extract username from JWT token
    private String getUsernameFromJwt(Jwt jwt) {
        return jwt.getClaimAsString("sub"); // Using 'sub' claim as username
    }

    @GetMapping
    public ResponseEntity<List<TodoDto>> getAllTodos(@AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);
        List<Todo> todos = todoRepository.findByUsername(username);
        List<TodoDto> todoDtos = todos.stream()
                .map(TodoDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(todoDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoDto> getTodoById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);
        Optional<Todo> todo = todoRepository.findById(id);

        if (todo.isEmpty() || !todo.get().getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(TodoDto.fromEntity(todo.get()));
    }

    @PostMapping
    public ResponseEntity<TodoDto> createTodo(@RequestBody TodoDto todoDto, @AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);

        Todo todo = todoDto.toEntity();
        todo.setUsername(username);

        Todo savedTodo = todoRepository.save(todo);
        return ResponseEntity.ok(TodoDto.fromEntity(savedTodo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoDto> updateTodo(@PathVariable Long id, @RequestBody TodoDto todoDto, @AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);

        Optional<Todo> existingTodo = todoRepository.findById(id);
        if (existingTodo.isEmpty() || !existingTodo.get().getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        Todo todo = existingTodo.get();
        todo.setTitle(todoDto.getTitle());
        todo.setDescription(todoDto.getDescription());
        todo.setCompleted(todoDto.isCompleted());

        Todo updatedTodo = todoRepository.save(todo);
        return ResponseEntity.ok(TodoDto.fromEntity(updatedTodo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);

        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isEmpty() || !todo.get().getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        todoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/completed")
    public ResponseEntity<List<TodoDto>> getCompletedTodos(@AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);
        List<Todo> todos = todoRepository.findByUsernameAndCompleted(username, true);
        List<TodoDto> todoDtos = todos.stream()
                .map(TodoDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(todoDtos);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TodoDto>> getPendingTodos(@AuthenticationPrincipal Jwt jwt) {
        String username = getUsernameFromJwt(jwt);
        List<Todo> todos = todoRepository.findByUsernameAndCompleted(username, false);
        List<TodoDto> todoDtos = todos.stream()
                .map(TodoDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(todoDtos);
    }
}
