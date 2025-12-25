package com.taskmanager.notificationservice.service;

import com.taskmanager.notificationservice.dto.NotificationResponse;
import com.taskmanager.notificationservice.dto.TaskEvent;
import com.taskmanager.notificationservice.model.Notification;
import com.taskmanager.notificationservice.model.NotificationType;
import com.taskmanager.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    @Transactional
    public void createNotificationFromEvent(TaskEvent event) {
        String eventType = event.getEventType().toUpperCase();
        
        // Only create notification if task is assigned to someone
        if (event.getAssignedTo() == null) {
            return;
        }
        
        String message = buildNotificationMessage(event);
        NotificationType type = mapEventTypeToNotificationType(eventType);
        
        Notification notification = Notification.builder()
                .userId(event.getAssignedTo())
                .message(message)
                .type(type)
                .relatedTaskId(event.getTaskId())
                .isRead(false)
                .build();
        
        notificationRepository.save(notification);
        log.info("Created notification for user: {}", event.getAssignedTo());
    }
    
    public List<NotificationResponse> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<NotificationResponse> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }
    
    @Transactional
    public NotificationResponse markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        notification.setIsRead(true);
        Notification updated = notificationRepository.save(notification);
        
        return mapToResponse(updated);
    }
    
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = 
            notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
        
        unreadNotifications.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);
    }
    
    private String buildNotificationMessage(TaskEvent event) {
        String eventType = event.getEventType().toUpperCase();
        
        return switch (eventType) {
            case "ASSIGNED" -> 
                String.format("You have been assigned to task: \"%s\"", event.getTaskTitle());
            case "UPDATED" -> 
                String.format("Task \"%s\" has been updated", event.getTaskTitle());
            case "CREATED" -> 
                String.format("New task created: \"%s\"", event.getTaskTitle());
            case "COMPLETED" -> 
                String.format("Task \"%s\" has been completed", event.getTaskTitle());
            default -> 
                String.format("Update on task: \"%s\"", event.getTaskTitle());
        };
    }
    
    private NotificationType mapEventTypeToNotificationType(String eventType) {
        return switch (eventType) {
            case "ASSIGNED" -> NotificationType.TASK_ASSIGNED;
            case "UPDATED" -> NotificationType.TASK_UPDATED;
            case "CREATED" -> NotificationType.TASK_CREATED;
            case "COMPLETED" -> NotificationType.TASK_COMPLETED;
            default -> NotificationType.TASK_UPDATED;
        };
    }
    
    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .message(notification.getMessage())
                .type(notification.getType())
                .relatedTaskId(notification.getRelatedTaskId())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}