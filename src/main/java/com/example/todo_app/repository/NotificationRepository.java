package com.example.todo_app.repository;

import com.example.todo_app.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserId(Long userId);

    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.read = false")
    List<Notification> findPendingByUserId(@Param("userId") Long userId);
}