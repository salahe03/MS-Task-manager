package com.taskmanager.task_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BoardRequest {
    
    @NotBlank(message = "Board name is required")
    private String name;
    
    private String description;
}