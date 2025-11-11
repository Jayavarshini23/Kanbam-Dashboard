package com.kanban.controller;

import com.kanban.model.BoardColumn;
import com.kanban.service.ColumnService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/columns")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173"})
public class ColumnController {
    private final ColumnService columnService;

    @GetMapping
    public List<BoardColumn> list() {
        return columnService.listColumns();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoardColumn create(@RequestBody BoardColumn payload) {
        return columnService.create(payload);
    }

    @PatchMapping("/{id}")
    public BoardColumn update(@PathVariable Long id, @RequestBody BoardColumn payload) {
        return columnService.update(id, payload);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        columnService.delete(id);
    }

    @PostMapping("/reorder")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reorder(@RequestBody ReorderRequest req) {
        columnService.reorder(req.getOrderedIds());
    }

    @Data
    public static class ReorderRequest {
        private List<Long> orderedIds;
    }
}
