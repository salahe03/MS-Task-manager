package com.taskmanager.task_service.repository;

import com.taskmanager.task_service.model.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {
    List<Board> findByCreatedBy(Long userId);
}