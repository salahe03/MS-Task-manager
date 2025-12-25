package com.taskmanager.task_service.repository;

import com.taskmanager.task_service.model.Task;
import com.taskmanager.task_service.model.TaskPriority;
import com.taskmanager.task_service.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByBoardId(Long boardId);
    List<Task> findByAssignedTo(Long userId);
    List<Task> findByBoardIdAndStatus(Long boardId, TaskStatus status);
    List<Task> findByBoardIdAndPriority(Long boardId, TaskPriority priority);
    List<Task> findByBoardIdAndAssignedTo(Long boardId, Long userId);
}