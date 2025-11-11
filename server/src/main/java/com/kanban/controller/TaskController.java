package com.kanban.controller;

import com.kanban.model.BoardColumn;
import com.kanban.model.Task;
import com.kanban.service.TaskService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173"})
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public List<Task> list(@RequestParam(required = false) Long columnId) {
        return taskService.list(columnId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@RequestBody Task payload) {
        return taskService.create(payload);
    }

    @PatchMapping("/{id}")
    public Task update(@PathVariable Long id, @RequestBody Task payload) {
        return taskService.update(id, payload);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }

    @PostMapping("/move")
    public Task move(@RequestBody MoveRequest req) {
        return taskService.move(req.getTaskId(), req.getToColumnId(), req.getToPosition());
    }

    @Data
    public static class MoveRequest {
        private Long taskId;
        private Long toColumnId;
        private int toPosition;
    }
}
