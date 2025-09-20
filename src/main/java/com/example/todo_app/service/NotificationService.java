package com.example.todo_app.service;

import com.example.todo_app.model.Notification;
import com.example.todo_app.repository.NotificationRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Caching(evict = {
            @CacheEvict(value = "notifications", allEntries = true),
            @CacheEvict(value = "userNotifications", key = "#notification.userId"),
            @CacheEvict(value = "userPendingNotifications", key = "#notification.userId")
    })
    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Cacheable(value = "userNotifications", key = "#userId")
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Cacheable(value = "userPendingNotifications", key = "#userId")
    public List<Notification> getPendingUserNotifications(Long userId) {
        return notificationRepository.findPendingByUserId(userId);
    }

    @Cacheable(value = "notifications", key = "#id")
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
    }
}