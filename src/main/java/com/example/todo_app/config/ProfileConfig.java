package com.example.todo_app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class ProfileConfig {

    @Configuration
    @Profile("inmemory")
    static class InMemoryConfig {
        // Конфигурация для in-memory профиля (оставлена для обратной совместимости)
    }

    @Configuration
    @Profile("jpa")
    static class JpaConfig {
        // Конфигурация для JPA профиля
    }
}