package com.taskmanager.task_service.dto;

import com.taskmanager.task_service.model.TaskPriority;
import com.taskmanager.task_service.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {
    
    @NotNull(message = "Board ID is required")
    private Long boardId;
    
    @NotBlank(message = "Task title is required")
    private String title;
    
    private String description;
    
    private TaskStatus status = TaskStatus.TODO;
    
    private TaskPriority priority = TaskPriority.MEDIUM;
    
    private Long assignedTo;
    
    private LocalDate dueDate;
}