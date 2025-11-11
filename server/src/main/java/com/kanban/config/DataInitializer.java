package com.kanban.config;

import com.kanban.model.BoardColumn;
import com.kanban.repository.BoardColumnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final BoardColumnRepository columnRepository;

    @Bean
    CommandLineRunner seedColumns() {
        return args -> {
            if (columnRepository.count() == 0) {
                BoardColumn todo = BoardColumn.builder().name("To Do").position(0).build();
                BoardColumn inprog = BoardColumn.builder().name("In Progress").position(1).build();
                BoardColumn done = BoardColumn.builder().name("Done").position(2).build();
                columnRepository.saveAll(List.of(todo, inprog, done));
            }
        };
    }
}
