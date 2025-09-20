package com.example.todo_app.service;

import com.example.todo_app.model.Task;
import com.example.todo_app.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduledTasksService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTasksService.class);

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;
    private final RabbitMQProducer rabbitMQProducer;

    @Autowired
    public ScheduledTasksService(TaskRepository taskRepository,
                                 NotificationService notificationService,
                                 RabbitMQProducer rabbitMQProducer) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
        this.rabbitMQProducer = rabbitMQProducer;
    }

    // Проверяем просроченные задачи каждые 5 минут
    @Scheduled(fixedRate = 300000) // 5 минут в миллисекундах
    public void checkOverdueTasks() {
        logger.info("Checking for overdue tasks...");
        List<Task> overdueTasks = taskRepository.findOverdueTasks(LocalDateTime.now());

        for (Task task : overdueTasks) {
            logger.info("Task {} is overdue: {}", task.getId(), task.getTitle());
            sendOverdueNotificationAsync(task);
        }

        logger.info("Found {} overdue tasks", overdueTasks.size());
    }


    private boolean isTaskOverdue(Task task) {
        return !task.isCompleted() &&
                !task.isDeleted() &&
                task.getTargetDate() != null &&
                task.getTargetDate().isBefore(LocalDateTime.now());
    }

    @Async
    public void sendOverdueNotificationAsync(Task task) {
        try {
            // Создаем уведомление о просроченной задаче
            com.example.todo_app.model.Notification notification = new com.example.todo_app.model.Notification();
            notification.setUserId(task.getUserId());
            notification.setMessage("Task '" + task.getTitle() + "' is overdue!");
            notification.setRead(false);

            notificationService.createNotification(notification);
            logger.info("Created overdue notification for task: {}", task.getId());

            // Также отправляем сообщение в RabbitMQ
            com.example.todo_app.dto.TaskNotificationMessage message =
                    new com.example.todo_app.dto.TaskNotificationMessage(
                            task.getId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getCreationDate(),
                            task.getTargetDate(),
                            task.getUserId(),
                            "TASK_OVERDUE"
                    );

            rabbitMQProducer.sendTaskNotification(message);
            logger.info("Sent overdue notification to RabbitMQ for task: {}", task.getId());

        } catch (Exception e) {
            logger.error("Error sending overdue notification for task {}: {}", task.getId(), e.getMessage());
        }
    }

    // Очистка старых уведомлений каждый день в полночь
    @Scheduled(cron = "0 0 0 * * ?") // каждый день в полночь
    @Async
    public void cleanOldNotifications() {
        logger.info("Starting cleanup of old notifications...");
        // Здесь можно добавить логику очистки старых уведомлений
        // Например, удалять прочитанные уведомления старше 30 дней
        logger.info("Old notifications cleanup completed");
    }
}