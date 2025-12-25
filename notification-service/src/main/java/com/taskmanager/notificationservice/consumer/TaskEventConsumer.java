package com.taskmanager.notificationservice.consumer;

import com.taskmanager.notificationservice.dto.TaskEvent;
import com.taskmanager.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaskEventConsumer {
    
    private final NotificationService notificationService;
    
    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleTaskEvent(TaskEvent event) {
        try {
            log.info("Received event: {} for task: {}", event.getEventType(), event.getTaskId());
            notificationService.createNotificationFromEvent(event);
        } catch (Exception e) {
            log.error("Error processing event: {}", e.getMessage(), e);
        }
    }
}