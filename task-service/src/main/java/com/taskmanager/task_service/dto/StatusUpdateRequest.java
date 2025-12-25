package com.taskmanager.task_service.dto;


import com.taskmanager.task_service.model.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    
    @NotNull(message = "Status is required")
    private TaskStatus status;
}