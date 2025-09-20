package com.example.todo_app.service;

import com.example.todo_app.model.Task;
import com.example.todo_app.repository.TaskRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "userTasks", key = "#task.userId")
    })
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    @Cacheable(value = "userTasks", key = "#userId")
    public List<Task> getAllUserTasks(Long userId) {
        return taskRepository.findByUserIdAndDeletedFalse(userId);
    }

    @Cacheable(value = "userPendingTasks", key = "#userId")
    public List<Task> getPendingUserTasks(Long userId) {
        return taskRepository.findPendingByUserId(userId);
    }

    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "userTasks", key = "#task.userId"),
            @CacheEvict(value = "userPendingTasks", key = "#task.userId")
    })
    public void deleteTask(Long id) {
        taskRepository.findById(id).ifPresent(task -> {
            task.setDeleted(true);
            taskRepository.save(task);
        });
    }

    @Cacheable(value = "tasks", key = "#id")
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }
}