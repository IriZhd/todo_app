package com.example.todo_app.service;

import com.example.todo_app.model.User;
import com.example.todo_app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "testuser", "password", "test@example.com");
    }

    @Test
    void registerUser_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(java.util.Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.registerUser(testUser);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_UsernameExists() {
        when(userRepository.findByUsername("testuser")).thenReturn(java.util.Optional.of(testUser));

        assertThrows(RuntimeException.class, () -> userService.registerUser(testUser));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginUser_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(java.util.Optional.of(testUser));

        User result = userService.loginUser("testuser", "password");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void loginUser_InvalidCredentials() {
        when(userRepository.findByUsername("testuser")).thenReturn(java.util.Optional.of(testUser));

        assertThrows(RuntimeException.class, () -> userService.loginUser("testuser", "wrongpassword"));
    }

    @Test
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(testUser));

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.getUserById(1L));
    }
}