package com.taskmanager.notificationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.name}")
    private String queueName;

    /**
     * Define the queue.
     * We use QueueBuilder.durable() which is the modern fluent API.
     */
    @Bean
    public Queue taskQueue() {
        return QueueBuilder.durable(queueName).build();
    }

    /**
     * Configures the JSON message converter.
     * Uses Jackson2JsonMessageConverter (Standard for Spring Boot 3.x).
     * This tells RabbitMQ to deserialize incoming JSON messages into Java objects automatically.
     */
    @Bean
    public MessageConverter converter() {
        return new JacksonJsonMessageConverter();
    }
}