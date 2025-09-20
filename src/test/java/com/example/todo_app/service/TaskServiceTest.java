package com.example.todo_app.service;

import com.example.todo_app.model.Task;
import com.example.todo_app.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task testTask;

    @BeforeEach
    void setUp() {
        testTask = new Task(1L, "Test Task", "Test Description",
                LocalDateTime.now(), LocalDateTime.now().plusDays(1),
                false, false, 1L);
    }

    @Test
    void createTask_Success() {
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        Task result = taskService.createTask(testTask);

        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getAllUserTasks_Success() {
        when(taskRepository.findPendingByUserId(1L)).thenReturn(Arrays.asList(testTask));

        List<Task> result = taskService.getAllUserTasks(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Task", result.get(0).getTitle());
    }

    @Test
    void getPendingUserTasks_Success() {
        when(taskRepository.findPendingByUserId(1L)).thenReturn(Arrays.asList(testTask));

        List<Task> result = taskService.getPendingUserTasks(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertFalse(result.get(0).isCompleted());
    }

    @Test
    void deleteTask_Success() {
        doNothing().when(taskRepository).deleteById(1L);

        assertDoesNotThrow(() -> taskService.deleteTask(1L));
        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    void getTaskById_Success() {
        when(taskRepository.findById(1L)).thenReturn(java.util.Optional.of(testTask));

        Task result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getTaskById_NotFound() {
        when(taskRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.getTaskById(1L));
    }
}