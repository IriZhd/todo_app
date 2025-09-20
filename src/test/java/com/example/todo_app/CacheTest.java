package com.example.todo_app;

import com.example.todo_app.model.User;
import com.example.todo_app.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CacheTest {

    @Autowired
    private UserService userService;

    @Autowired
    private CacheManager cacheManager;

    @Test
    void testUserCaching() {
        User user = new User(null, "cacheuser", "cachepass", "cache@example.com");
        User savedUser = userService.registerUser(user);

        // Первый вызов - должен быть из базы данных
        User user1 = userService.getUserById(savedUser.getId());

        // Второй вызов - должен быть из кэша
        User user2 = userService.getUserById(savedUser.getId());

        assertEquals(user1.getId(), user2.getId());

        // Проверяем, что данные действительно кэшируются
        assertNotNull(cacheManager.getCache("users").get(savedUser.getId(), User.class));
    }
}