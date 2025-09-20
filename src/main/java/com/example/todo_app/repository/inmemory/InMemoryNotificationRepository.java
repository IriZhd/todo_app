package com.example.todo_app.repository.inmemory;

import com.example.todo_app.model.Notification;
import com.example.todo_app.repository.NotificationRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryNotificationRepository implements NotificationRepository {
    private final Map<Long, Notification> notifications = new HashMap<>();
    private final AtomicLong counter = new AtomicLong();

    @Override
    public Notification save(Notification notification) {
        if (notification.getId() == null) {
            notification.setId(counter.incrementAndGet());
            notification.setCreatedAt(java.time.LocalDateTime.now());
        }
        notifications.put(notification.getId(), notification);
        return notification;
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return Optional.ofNullable(notifications.get(id));
    }

    @Override
    public List<Notification> findAll() {
        return new ArrayList<>(notifications.values());
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        return notifications.values().stream()
                .filter(notification -> notification.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Notification> findPendingByUserId(Long userId) {
        return notifications.values().stream()
                .filter(notification -> notification.getUserId().equals(userId) &&
                        !notification.isRead())
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        notifications.remove(id);
    }
}