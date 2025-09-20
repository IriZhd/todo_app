package com.example.todo_app.repository;

import com.example.todo_app.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(Long id);
    List<Task> findAll();
    List<Task> findByUserId(Long userId);
    List<Task> findPendingByUserId(Long userId);
    void deleteById(Long id);
}