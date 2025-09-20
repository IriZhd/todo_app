package com.example.todo_app.service;

import com.example.todo_app.dto.TaskNotificationMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQProducer {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    @Autowired
    public RabbitMQProducer(RabbitTemplate rabbitTemplate,
                            @Value("${rabbitmq.exchange:todo-exchange}") String exchange,
                            @Value("${rabbitmq.routing-key:todo-routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void sendTaskNotification(TaskNotificationMessage message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        System.out.println("Sent message to RabbitMQ: " + message);
    }
}