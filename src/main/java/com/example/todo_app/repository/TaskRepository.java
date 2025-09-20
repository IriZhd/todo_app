package com.example.todo_app.repository;

import com.example.todo_app.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserIdAndDeletedFalse(Long userId);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.completed = false AND t.deleted = false")
    List<Task> findPendingByUserId(@Param("userId") Long userId);

    List<Task> findByDeletedFalse();

    // Новый метод для поиска просроченных задач
    @Query("SELECT t FROM Task t WHERE t.completed = false AND t.deleted = false AND t.targetDate < :currentDate")
    List<Task> findOverdueTasks(@Param("currentDate") LocalDateTime currentDate);
}