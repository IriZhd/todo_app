package com.example.todo_app.service;

import com.example.todo_app.dto.TaskNotificationMessage;
import com.example.todo_app.model.Task;
import com.example.todo_app.repository.TaskRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final RabbitMQProducer rabbitMQProducer;

    public TaskService(TaskRepository taskRepository, RabbitMQProducer rabbitMQProducer) {
        this.taskRepository = taskRepository;
        this.rabbitMQProducer = rabbitMQProducer;
    }

    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "userTasks", key = "#task.userId")
    })
    public Task createTask(Task task) {
        // Установим дату создания, если она не установлена
        if (task.getCreationDate() == null) {
            task.setCreationDate(LocalDateTime.now());
        }

        Task savedTask = taskRepository.save(task);

        // Send notification to RabbitMQ
        TaskNotificationMessage message = new TaskNotificationMessage(
                savedTask.getId(),
                savedTask.getTitle(),
                savedTask.getDescription(),
                savedTask.getCreationDate(),
                savedTask.getTargetDate(),
                savedTask.getUserId(),
                "TASK_CREATED"
        );

        rabbitMQProducer.sendTaskNotification(message);

        return savedTask;
    }

    public List<Task> getAllUserTasks(Long userId) {
        return taskRepository.findByUserIdAndDeletedFalse(userId);
    }

    public List<Task> getPendingUserTasks(Long userId) {
        return taskRepository.findPendingByUserId(userId);
    }

    public void deleteTask(Long id) {
        taskRepository.findById(id).ifPresent(task -> {
            task.setDeleted(true);
            taskRepository.save(task);
        });
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }
}