package com.kanban.service;

import com.kanban.model.BoardColumn;
import com.kanban.model.Task;
import com.kanban.repository.BoardColumnRepository;
import com.kanban.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final BoardColumnRepository columnRepository;

    public List<Task> list(Long columnId) {
        if (columnId != null) return taskRepository.findByColumnIdOrderByPositionAsc(columnId);
        return taskRepository.findAll();
    }

    public Task create(Task task) {
        if (task.getColumn() == null || task.getColumn().getId() == null) throw new IllegalArgumentException("column required");
        BoardColumn column = columnRepository.findById(task.getColumn().getId()).orElseThrow();
        task.setColumn(column);
        if (task.getPosition() == null) task.setPosition(taskRepository.findByColumnIdOrderByPositionAsc(column.getId()).size());
        return taskRepository.save(task);
    }

    public Task update(Long id, Task payload) {
        Task t = taskRepository.findById(id).orElseThrow();
        if (payload.getTitle() != null) t.setTitle(payload.getTitle());
        if (payload.getDescription() != null) t.setDescription(payload.getDescription());
        if (payload.getPriority() != null) t.setPriority(payload.getPriority());
        if (payload.getDueDate() != null) t.setDueDate(payload.getDueDate());
        if (payload.getPosition() != null) t.setPosition(payload.getPosition());
        return taskRepository.save(t);
    }

    public void delete(Long id) {
        taskRepository.deleteById(id);
    }

    @Transactional
    public Task move(Long taskId, Long toColumnId, int toPosition) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        Long fromColumnId = task.getColumn().getId();
        BoardColumn toColumn = columnRepository.findById(toColumnId).orElseThrow();

        // Reindex source column tasks excluding the moving one
        List<Task> fromTasks = new ArrayList<>(taskRepository.findByColumnIdOrderByPositionAsc(fromColumnId));
        fromTasks.removeIf(t -> t.getId().equals(taskId));
        for (int i = 0; i < fromTasks.size(); i++) {
            fromTasks.get(i).setPosition(i);
        }
        taskRepository.saveAll(fromTasks);

        // Insert into target column at toPosition and reindex
        List<Task> toTasks = new ArrayList<>(taskRepository.findByColumnIdOrderByPositionAsc(toColumnId));
        if (toPosition < 0) toPosition = 0;
        if (toPosition > toTasks.size()) toPosition = toTasks.size();
        toTasks.add(toPosition, task);
        for (int i = 0; i < toTasks.size(); i++) {
            Task t = toTasks.get(i);
            t.setColumn(toColumn);
            t.setPosition(i);
        }
        taskRepository.saveAll(toTasks);

        return taskRepository.findById(taskId).orElseThrow();
    }
}
