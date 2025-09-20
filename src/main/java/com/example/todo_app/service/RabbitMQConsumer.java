package com.example.todo_app.service;

import com.example.todo_app.dto.TaskNotificationMessage;
import com.example.todo_app.model.Notification;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQConsumer {

    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queue:todo-queue}")
    public void receiveMessage(TaskNotificationMessage message) {
        System.out.println("Received message from RabbitMQ: " + message);

        // Create notification based on the message
        Notification notification = new Notification();
        notification.setUserId(message.getUserId());
        notification.setMessage("Task '" + message.getTitle() + "' was created");

        notificationService.createNotification(notification);

        System.out.println("Notification created from RabbitMQ message");
    }
}