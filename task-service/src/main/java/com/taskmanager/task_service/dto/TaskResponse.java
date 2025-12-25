package com.taskmanager.task_service.dto;

import com.taskmanager.task_service.model.TaskPriority;
import com.taskmanager.task_service.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private Long id;
    private Long boardId;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private Long assignedTo;
    private Long createdBy;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}