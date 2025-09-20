package com.example.todo_app.repository.inmemory;

import com.example.todo_app.model.Task;
import com.example.todo_app.repository.TaskRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new HashMap<>();
    private final AtomicLong counter = new AtomicLong();

    @Override
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(counter.incrementAndGet());
            task.setCreationDate(java.time.LocalDateTime.now());
        }
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values()).stream()
                .filter(task -> !task.isDeleted())
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByUserId(Long userId) {
        return tasks.values().stream()
                .filter(task -> task.getUserId().equals(userId) && !task.isDeleted())
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findPendingByUserId(Long userId) {
        return tasks.values().stream()
                .filter(task -> task.getUserId().equals(userId) &&
                        !task.isCompleted() &&
                        !task.isDeleted())
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        Task task = tasks.get(id);
        if (task != null) {
            task.setDeleted(true);
            tasks.put(id, task);
        }
    }
}