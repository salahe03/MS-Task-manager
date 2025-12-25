package com.taskmanager.task_service.service;

import com.taskmanager.task_service.dto.TaskEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {
    
    private final AmqpTemplate amqpTemplate;
    
    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;
    
    public void publishTaskEvent(TaskEvent event) {
        try {
            String routingKey = "task." + event.getEventType().toLowerCase();
            amqpTemplate.convertAndSend(exchangeName, routingKey, event);
            log.info("Published event: {} for task: {}", event.getEventType(), event.getTaskId());
        } catch (Exception e) {
            log.error("Error publishing event: {}", e.getMessage(), e);
        }
    }
}