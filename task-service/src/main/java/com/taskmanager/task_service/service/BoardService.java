package com.taskmanager.task_service.service;

import com.taskmanager.task_service.dto.BoardRequest;
import com.taskmanager.task_service.dto.BoardResponse;
import com.taskmanager.task_service.dto.TaskResponse;
import com.taskmanager.task_service.model.Board;
import com.taskmanager.task_service.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoardService {
    
    private final BoardRepository boardRepository;
    private final TaskService taskService;
    
    @Transactional
    public BoardResponse createBoard(BoardRequest request, Long userId) {
        Board board = Board.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdBy(userId)
                .build();
        
        Board savedBoard = boardRepository.save(board);
        return mapToResponse(savedBoard);
    }
    
    public BoardResponse getBoardById(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Board not found"));
        
        BoardResponse response = mapToResponse(board);
        List<TaskResponse> tasks = taskService.getTasksByBoardId(id);
        response.setTasks(tasks);
        response.setTaskCount(tasks.size());
        
        return response;
    }
    
    public List<BoardResponse> getAllBoards() {
        return boardRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<BoardResponse> getBoardsByUserId(Long userId) {
        return boardRepository.findByCreatedBy(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteBoard(Long id) {
        if (!boardRepository.existsById(id)) {
            throw new RuntimeException("Board not found");
        }
        boardRepository.deleteById(id);
    }
    
    private BoardResponse mapToResponse(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .name(board.getName())
                .description(board.getDescription())
                .createdBy(board.getCreatedBy())
                .createdAt(board.getCreatedAt())
                .updatedAt(board.getUpdatedAt())
                .build();
    }
}