package com.kanban.service;

import com.kanban.model.BoardColumn;
import com.kanban.repository.BoardColumnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ColumnService {
    private final BoardColumnRepository columnRepository;

    public List<BoardColumn> listColumns() {
        return columnRepository.findAllByOrderByPositionAsc();
    }

    public BoardColumn create(BoardColumn column) {
        return columnRepository.save(column);
    }

    public BoardColumn update(Long id, BoardColumn payload) {
        BoardColumn c = columnRepository.findById(id).orElseThrow();
        if (payload.getName() != null) c.setName(payload.getName());
        if (payload.getPosition() != null) c.setPosition(payload.getPosition());
        return columnRepository.save(c);
    }

    public void delete(Long id) {
        columnRepository.deleteById(id);
    }

    @Transactional
    public void reorder(List<Long> orderedIds) {
        List<BoardColumn> columns = columnRepository.findAllByOrderByPositionAsc();
        for (int i = 0; i < orderedIds.size(); i++) {
            Long id = orderedIds.get(i);
            for (BoardColumn c : columns) {
                if (c.getId().equals(id)) {
                    c.setPosition(i);
                }
            }
        }
        columnRepository.saveAll(columns);
    }
}
