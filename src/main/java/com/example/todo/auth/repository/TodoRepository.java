package com.example.todo.auth.repository;

import com.example.todo.auth.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUsername(String username);
    List<Todo> findByUsernameAndCompleted(String username, boolean completed);
    void deleteByUsernameAndId(String username, Long id);
}
