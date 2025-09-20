package com.example.todo_app.repository;

import com.example.todo_app.model.Notification;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository {
    Notification save(Notification notification);
    Optional<Notification> findById(Long id);
    List<Notification> findAll();
    List<Notification> findByUserId(Long userId);
    List<Notification> findPendingByUserId(Long userId);
    void deleteById(Long id);
}