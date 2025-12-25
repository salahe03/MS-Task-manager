package com.taskmanager.task_service.service;

import com.taskmanager.task_service.dto.*;
import com.taskmanager.task_service.model.Board;
import com.taskmanager.task_service.model.Task;
import com.taskmanager.task_service.model.TaskStatus;
import com.taskmanager.task_service.repository.BoardRepository;
import com.taskmanager.task_service.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final BoardRepository boardRepository;
    private final EventPublisher eventPublisher;
    
    @Transactional
    public TaskResponse createTask(TaskRequest request, Long userId) {
        Board board = boardRepository.findById(request.getBoardId())
                .orElseThrow(() -> new RuntimeException("Board not found"));
        
        Task task = Task.builder()
                .board(board)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .priority(request.getPriority())
                .assignedTo(request.getAssignedTo())
                .createdBy(userId)
                .dueDate(request.getDueDate())
                .build();
        
        Task savedTask = taskRepository.save(task);
        
        // Publish task created event
        TaskEvent event = TaskEvent.builder()
                .eventType("CREATED")
                .taskId(savedTask.getId())
                .taskTitle(savedTask.getTitle())
                .assignedTo(savedTask.getAssignedTo())
                .assignedBy(userId)
                .timestamp(LocalDateTime.now())
                .build();
        eventPublisher.publishTaskEvent(event);
        
        // If task is assigned, publish assignment event
        if (savedTask.getAssignedTo() != null) {
            TaskEvent assignEvent = TaskEvent.builder()
                    .eventType("ASSIGNED")
                    .taskId(savedTask.getId())
                    .taskTitle(savedTask.getTitle())
                    .assignedTo(savedTask.getAssignedTo())
                    .assignedBy(userId)
                    .timestamp(LocalDateTime.now())
                    .build();
            eventPublisher.publishTaskEvent(assignEvent);
        }
        
        return mapToResponse(savedTask);
    }
    
    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        return mapToResponse(task);
    }
    
    public List<TaskResponse> getTasksByBoardId(Long boardId) {
        return taskRepository.findByBoardId(boardId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<TaskResponse> getTasksByUserId(Long userId) {
        return taskRepository.findByAssignedTo(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request, Long userId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        
        Task updatedTask = taskRepository.save(task);
        
        // Publish task updated event
        TaskEvent event = TaskEvent.builder()
                .eventType("UPDATED")
                .taskId(updatedTask.getId())
                .taskTitle(updatedTask.getTitle())
                .assignedTo(updatedTask.getAssignedTo())
                .assignedBy(userId)
                .timestamp(LocalDateTime.now())
                .build();
        eventPublisher.publishTaskEvent(event);
        
        return mapToResponse(updatedTask);
    }
    
    @Transactional
    public TaskResponse updateTaskStatus(Long id, StatusUpdateRequest request, Long userId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setStatus(request.getStatus());
        Task updatedTask = taskRepository.save(task);
        
        // Publish status update event
        TaskEvent event = TaskEvent.builder()
                .eventType("UPDATED")
                .taskId(updatedTask.getId())
                .taskTitle(updatedTask.getTitle())
                .assignedTo(updatedTask.getAssignedTo())
                .assignedBy(userId)
                .timestamp(LocalDateTime.now())
                .build();
        eventPublisher.publishTaskEvent(event);
        
        return mapToResponse(updatedTask);
    }
    
    @Transactional
    public TaskResponse assignTask(Long id, AssignTaskRequest request, Long userId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setAssignedTo(request.getUserId());
        Task updatedTask = taskRepository.save(task);
        
        // Publish task assigned event
        TaskEvent event = TaskEvent.builder()
                .eventType("ASSIGNED")
                .taskId(updatedTask.getId())
                .taskTitle(updatedTask.getTitle())
                .assignedTo(updatedTask.getAssignedTo())
                .assignedBy(userId)
                .timestamp(LocalDateTime.now())
                .build();
        eventPublisher.publishTaskEvent(event);
        
        return mapToResponse(updatedTask);
    }
    
    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new RuntimeException("Task not found");
        }
        taskRepository.deleteById(id);
    }
    
    private TaskResponse mapToResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .boardId(task.getBoard().getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .assignedTo(task.getAssignedTo())
                .createdBy(task.getCreatedBy())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}